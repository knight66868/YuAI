package com.yupi.yuaicodemother.service;


import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.yupi.yuaicodemother.model.dto.user.UserUpdateRequest;
import com.yupi.yuaicodemother.model.dto.user.UserQueryRequest;
import com.yupi.yuaicodemother.model.entity.User;
import com.yupi.yuaicodemother.model.vo.LoginUserVO;
import com.yupi.yuaicodemother.model.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author <a href="https://github.com/knight66868">程序员大禹</a>
 */
public interface UserService extends IService<User> {
    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);


    /**
     * 加密
     *
     * @param userPassword 用户密码
     * @return 加密后的密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取脱敏后的自己登入用户信息
     *
     * @return 当前登录用户
     */
    LoginUserVO getLoginUserVO(User user);

    /**
     * 获取脱敏后的用户信息
     * @param user 用户信息
     * @return
     */
    UserVO getUserVO(User user);

    /**
     * 获取脱敏后的用户信息（分页）
     * @param userList 用户信息
     * @return
     */
    List<UserVO> getUserVOList(List<User> userList);

    /**
     * 根据查询条件构造数据查询参数
     * @param userQueryRequest
     * @return
     */
    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);


    /**
     *  用户登入
     *
     * @param userAccount 用户账户
     * @param userPassword 用户密码
     * @param request
     * @return
     */
    LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获取当前登录用户
     *
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 用户登出
     *
     * @param request
     * @return 退出是否成功
     */
    boolean userLogout(HttpServletRequest request);

    /**
     * 更新用户资料
     * 普通用户只能修改自己的昵称、头像和简介，管理员可以修改任意用户并调整角色
     *
     * @param userUpdateRequest 更新请求
     * @param loginUser         当前登录用户
     * @return 是否更新成功
     */
    boolean updateUserProfile(UserUpdateRequest userUpdateRequest, User loginUser);

    /**
     * 上传用户头像到本地存储
     *
     * @param file 头像文件
     * @return 生成的文件名
     */
    String uploadUserAvatar(MultipartFile file);

}
