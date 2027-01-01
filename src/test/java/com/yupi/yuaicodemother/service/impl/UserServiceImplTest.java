package com.yupi.yuaicodemother.service.impl;

import com.yupi.yuaicodemother.constant.AppConstant;
import com.yupi.yuaicodemother.exception.BusinessException;
import com.yupi.yuaicodemother.exception.ErrorCode;
import com.yupi.yuaicodemother.model.dto.user.UserUpdateRequest;
import com.yupi.yuaicodemother.model.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceImplTest {

    private final List<Path> filesToClean = new ArrayList<>();

    @AfterEach
    void cleanUploadedFiles() throws IOException {
        for (Path file : filesToClean) {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void normalUserCanUpdateOwnProfile() {
        User existing = User.builder().id(1L).userRole("user").userName("旧昵称").build();
        StubUserService userService = new StubUserService(existing);
        User loginUser = User.builder().id(1L).userRole("user").build();
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(1L);
        request.setUserName("  新昵称  ");
        request.setUserAvatar("/api/user/avatar/test.png");
        request.setUserProfile("  个人简介  ");

        boolean result = userService.updateUserProfile(request, loginUser);

        assertTrue(result);
        assertNotNull(userService.updatedUser);
        assertEquals(1L, userService.updatedUser.getId());
        assertEquals("新昵称", userService.updatedUser.getUserName());
        assertEquals("/api/user/avatar/test.png", userService.updatedUser.getUserAvatar());
        assertEquals("个人简介", userService.updatedUser.getUserProfile());
        assertNull(userService.updatedUser.getUserRole());
    }

    @Test
    void normalUserCannotUpdateOtherUser() {
        User existing = User.builder().id(2L).userRole("user").build();
        StubUserService userService = new StubUserService(existing);
        User loginUser = User.builder().id(1L).userRole("user").build();
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(2L);
        request.setUserName("越权修改");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> userService.updateUserProfile(request, loginUser));

        assertEquals(ErrorCode.NO_AUTH_ERROR.getCode(), exception.getCode());
        assertNull(userService.updatedUser);
    }

    @Test
    void normalUserCannotEscalateRole() {
        User existing = User.builder().id(1L).userRole("user").build();
        StubUserService userService = new StubUserService(existing);
        User loginUser = User.builder().id(1L).userRole("user").build();
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(1L);
        request.setUserRole("admin");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> userService.updateUserProfile(request, loginUser));

        assertEquals(ErrorCode.NO_AUTH_ERROR.getCode(), exception.getCode());
        assertNull(userService.updatedUser);
    }

    @Test
    void adminCanUpdateOtherUserRole() {
        User existing = User.builder().id(2L).userRole("user").build();
        StubUserService userService = new StubUserService(existing);
        User admin = User.builder().id(1L).userRole("admin").build();
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(2L);
        request.setUserRole("admin");

        boolean result = userService.updateUserProfile(request, admin);

        assertTrue(result);
        assertNotNull(userService.updatedUser);
        assertEquals(2L, userService.updatedUser.getId());
        assertEquals("admin", userService.updatedUser.getUserRole());
    }

    @Test
    void rejectsInvalidNickname() {
        User existing = User.builder().id(1L).userRole("user").build();
        StubUserService userService = new StubUserService(existing);
        User loginUser = User.builder().id(1L).userRole("user").build();
        UserUpdateRequest blankNameRequest = new UserUpdateRequest();
        blankNameRequest.setId(1L);
        blankNameRequest.setUserName("   ");

        BusinessException blankException = assertThrows(BusinessException.class,
                () -> userService.updateUserProfile(blankNameRequest, loginUser));
        assertEquals(ErrorCode.PARAMS_ERROR.getCode(), blankException.getCode());

        UserUpdateRequest longNameRequest = new UserUpdateRequest();
        longNameRequest.setId(1L);
        longNameRequest.setUserName("a".repeat(21));
        BusinessException longException = assertThrows(BusinessException.class,
                () -> userService.updateUserProfile(longNameRequest, loginUser));
        assertEquals(ErrorCode.PARAMS_ERROR.getCode(), longException.getCode());
    }

    @Test
    void uploadAvatarStoresFileLocally() throws IOException {
        UserServiceImpl userService = new UserServiceImpl();
        byte[] content = "fake-png-content".getBytes(StandardCharsets.UTF_8);
        MultipartFile file = new MockMultipartFile("file", "Avatar.PNG", "image/png", content);

        String fileName = userService.uploadUserAvatar(file);

        assertTrue(fileName.matches("^[a-f0-9]{32}\\.png$"));
        Path uploadedPath = Path.of(AppConstant.USER_AVATAR_ROOT_DIR).toAbsolutePath().normalize().resolve(fileName);
        filesToClean.add(uploadedPath);
        assertTrue(Files.isRegularFile(uploadedPath));
        assertArrayEquals(content, Files.readAllBytes(uploadedPath));
    }

    @Test
    void uploadAvatarRejectsInvalidFiles() {
        UserServiceImpl userService = new UserServiceImpl();
        MockMultipartFile emptyFile = new MockMultipartFile("file", "avatar.png", "image/png", new byte[0]);
        MockMultipartFile invalidExtension = new MockMultipartFile("file", "avatar.exe", "image/png",
                "x".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile invalidType = new MockMultipartFile("file", "avatar.png", "text/html",
                "x".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile tooLarge = new MockMultipartFile("file", "avatar.png", "image/png",
                new byte[5 * 1024 * 1024 + 1]);

        assertEquals(ErrorCode.PARAMS_ERROR.getCode(),
                assertThrows(BusinessException.class, () -> userService.uploadUserAvatar(emptyFile)).getCode());
        assertEquals(ErrorCode.PARAMS_ERROR.getCode(),
                assertThrows(BusinessException.class, () -> userService.uploadUserAvatar(invalidExtension)).getCode());
        assertEquals(ErrorCode.PARAMS_ERROR.getCode(),
                assertThrows(BusinessException.class, () -> userService.uploadUserAvatar(invalidType)).getCode());
        assertEquals(ErrorCode.PARAMS_ERROR.getCode(),
                assertThrows(BusinessException.class, () -> userService.uploadUserAvatar(tooLarge)).getCode());
    }

    private static class StubUserService extends UserServiceImpl {

        private final User existingUser;

        private User updatedUser;

        private StubUserService(User existingUser) {
            this.existingUser = existingUser;
        }

        @Override
        public User getById(java.io.Serializable id) {
            if (existingUser != null && existingUser.getId().equals(id)) {
                return existingUser;
            }
            return null;
        }

        @Override
        public boolean updateById(User entity) {
            this.updatedUser = entity;
            return true;
        }
    }
}
