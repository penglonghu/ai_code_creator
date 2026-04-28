package com.dtp.aicodecreator.service;

import com.dtp.aicodecreator.model.dto.UserAddRequest;
import com.dtp.aicodecreator.model.dto.UserQueryRequest;
import com.dtp.aicodecreator.model.dto.UserUpdateRequest;
import com.dtp.aicodecreator.model.entity.User;
import com.dtp.aicodecreator.model.vo.LoginUserVO;
import com.dtp.aicodecreator.model.vo.UserVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户服务
 *
 * @author dtp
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
     * 用户登录
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @return 脱敏后的用户信息
     */
    LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获取加密密码
     *
     * @param userPassword
     * @return
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取当前登录用户
     *
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 获取脱敏的已登录用户信息
     *
     * @param user
     * @return
     */
    LoginUserVO getLoginUserVO(User user);


    boolean userLoginOut(HttpServletRequest request);

    /**
     * 管理员创建用户
     *
     * @param userAddRequest 用户添加请求
     * @return 新用户ID
     */
    long addUser(UserAddRequest userAddRequest);

    /**
     * 管理员根据ID删除用户
     *
     * @param id 用户ID
     * @return 是否删除成功
     */
    boolean deleteUserById(Long id);

    /**
     * 管理员更新用户
     *
     * @param userUpdateRequest 用户更新请求
     * @return 是否更新成功
     */
    boolean updateUserById(UserUpdateRequest userUpdateRequest);

    /**
     * 管理员分页获取用户列表（脱敏）
     *
     * @param userQueryRequest 查询请求
     * @return 分页用户列表
     */
    Page<UserVO> listUserVOByPage(UserQueryRequest userQueryRequest);

    /**
     * 根据ID获取用户（脱敏）
     *
     * @param id 用户ID
     * @return 脱敏后的用户信息
     */
    UserVO getUserVOById(Long id);

    /**
     * 根据ID获取用户（未脱敏，仅管理员可用）
     *
     * @param id 用户ID
     * @return 完整用户信息
     */
    User getUserByIdAdmin(Long id);

    /**
     * 获取脱敏的用户信息
     *
     * @param user 用户实体
     * @return 脱敏后的用户信息
     */
    UserVO getUserVO(User user);
}
