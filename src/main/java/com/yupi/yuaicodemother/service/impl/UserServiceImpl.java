package com.yupi.yuaicodemother.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.yupi.yuaicodemother.constant.AppConstant;
import com.yupi.yuaicodemother.exception.BusinessException;
import com.yupi.yuaicodemother.exception.ErrorCode;
import com.yupi.yuaicodemother.model.dto.user.UserQueryRequest;
import com.yupi.yuaicodemother.model.dto.user.UserUpdateRequest;
import com.yupi.yuaicodemother.model.entity.User;
import com.yupi.yuaicodemother.mapper.UserMapper;
import com.yupi.yuaicodemother.model.enums.UserRoleEnum;
import com.yupi.yuaicodemother.model.vo.LoginUserVO;
import com.yupi.yuaicodemother.model.vo.UserVO;
import com.yupi.yuaicodemother.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户 服务层实现。
 *
 * @author <a href="https://github.com/knight66868">程序员大禹</a>
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>  implements UserService{

    // 修正常量名称（保持一致）
    private static final String USER_LOGIN_STATE = "user_login_state";

    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024L;

    private static final int MAX_USER_NAME_LENGTH = 20;

    private static final int MAX_USER_PROFILE_LENGTH = 200;

    private static final int MAX_USER_AVATAR_LENGTH = 1024;

    private static final Set<String> ALLOWED_AVATAR_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private static final Set<String> ALLOWED_AVATAR_CONTENT_TYPES =
            Set.of("image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp");

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        //1. 校验参数
        if (StrUtil.hasBlank(userAccount, userPassword, checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (!userPassword.equals(checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        //2.查询用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        long count = this.mapper.selectCountByQuery(queryWrapper);
        if (count > 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户已存在");
        }
        //3.密码加密
        String encryptPassword = getEncryptPassword(userPassword);

        //4.创建用户
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setUserRole(UserRoleEnum.USER.getValue());
        user.setUserName("无名");
        boolean save = this.save(user);
        if (!save){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败,数据库错误");
        }
        return user.getId();
    }

    @Override
    public String getEncryptPassword(String userPassword){
        //盐值，混淆密码
        final  String SALT = "yupi";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if(user == null){
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user ==  null){
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if (CollUtil.isEmpty(userList)){
            return new ArrayList<>();
        }
        return userList.stream()
                .map(this::getUserVO)
                .collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        return QueryWrapper.create()
                .eq("id", id)
                .eq("userRole", userRole)
                .like("userAccount", userAccount)
                .like("userName", userName)
                .like("userProfile", userProfile)
                .orderBy(sortField, "ascend".equals(sortOrder));
    }


    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        //1. 校验参数
        if (StrUtil.hasBlank(userAccount, userPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        //2.加密
        String encryptPassword = getEncryptPassword(userPassword);
        //3.查询用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = this.mapper.selectOneByQuery(queryWrapper);
        if (user == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        //4.如果用户存在，记录当前用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE, user);
        //5.返回脱敏后的用户信息
        return this.getLoginUserVO(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        //判断用户是否登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null){
             throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        //从数据库查询用户信息（追求性能的话可以注释，直接走缓存）
        Long userId = currentUser.getId();
        currentUser = this.mapper.selectOneById(userId);
        if (currentUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (userObj == null){
            throw  new BusinessException(ErrorCode.OPERATION_ERROR,"用户未登录");

        }
        //移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public boolean updateUserProfile(UserUpdateRequest userUpdateRequest, User loginUser) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null || userUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户 ID 不合法");
        }
        if (loginUser == null || loginUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        boolean isAdmin = UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole());
        if (!isAdmin && !loginUser.getId().equals(userUpdateRequest.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限修改其他用户资料");
        }
        User existUser = this.getById(userUpdateRequest.getId());
        if (existUser == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        User updateUser = new User();
        updateUser.setId(userUpdateRequest.getId());
        boolean hasUpdate = false;

        if (userUpdateRequest.getUserName() != null) {
            String userName = userUpdateRequest.getUserName().trim();
            if (StrUtil.isBlank(userName)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "昵称不能为空");
            }
            if (userName.length() > MAX_USER_NAME_LENGTH) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "昵称长度不能超过 20 个字符");
            }
            updateUser.setUserName(userName);
            hasUpdate = true;
        }

        if (userUpdateRequest.getUserAvatar() != null) {
            String userAvatar = userUpdateRequest.getUserAvatar().trim();
            if (userAvatar.length() > MAX_USER_AVATAR_LENGTH) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像地址长度不能超过 1024 个字符");
            }
            updateUser.setUserAvatar(userAvatar);
            hasUpdate = true;
        }

        if (userUpdateRequest.getUserProfile() != null) {
            String userProfile = userUpdateRequest.getUserProfile().trim();
            if (userProfile.length() > MAX_USER_PROFILE_LENGTH) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "个人简介长度不能超过 200 个字符");
            }
            updateUser.setUserProfile(userProfile);
            hasUpdate = true;
        }

        String requestedRole = userUpdateRequest.getUserRole();
        if (StrUtil.isNotBlank(requestedRole) && !requestedRole.equals(existUser.getUserRole())) {
            if (!isAdmin) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限修改用户角色");
            }
            if (UserRoleEnum.getEnumByValue(requestedRole) == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户角色不合法");
            }
            updateUser.setUserRole(requestedRole);
            hasUpdate = true;
        }

        if (!hasUpdate) {
            return true;
        }
        boolean result = this.updateById(updateUser);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新用户信息失败");
        }
        return true;
    }

    @Override
    public String uploadUserAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像文件不能为空");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像大小不能超过 5MB");
        }
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename) || !originalFilename.contains(".")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像文件名不合法");
        }
        String extension = StrUtil.subAfter(originalFilename, ".", true).toLowerCase(Locale.ROOT);
        if (!ALLOWED_AVATAR_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像格式仅支持 jpg、jpeg、png、gif、webp");
        }
        String contentType = file.getContentType();
        if (StrUtil.isBlank(contentType) || !ALLOWED_AVATAR_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像文件类型不合法");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path avatarRoot = Path.of(AppConstant.USER_AVATAR_ROOT_DIR).toAbsolutePath().normalize();
        Path targetPath = avatarRoot.resolve(fileName).normalize();
        if (!targetPath.startsWith(avatarRoot)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像文件路径不合法");
        }
        try {
            Files.createDirectories(avatarRoot);
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath);
            }
            return fileName;
        } catch (IOException e) {
            log.error("用户头像上传失败", e);
            try {
                Files.deleteIfExists(targetPath);
            } catch (IOException deleteException) {
                log.warn("清理上传失败的头像文件失败: {}", targetPath, deleteException);
            }
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "头像上传失败，请稍后重试");
        }
    }
}
