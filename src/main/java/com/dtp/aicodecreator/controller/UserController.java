package com.dtp.aicodecreator.controller;

import com.dtp.aicodecreator.annotation.AuthCheck;
import com.dtp.aicodecreator.common.BaseResponse;
import com.dtp.aicodecreator.common.ResultUtils;
import com.dtp.aicodecreator.exception.ErrorCode;
import com.dtp.aicodecreator.exception.ThrowUtils;
import com.dtp.aicodecreator.model.dto.UserAddRequest;
import com.dtp.aicodecreator.model.dto.UserLoginRequest;
import com.dtp.aicodecreator.model.dto.UserQueryRequest;
import com.dtp.aicodecreator.model.dto.UserRegisterRequest;
import com.dtp.aicodecreator.model.dto.UserUpdateRequest;
import com.dtp.aicodecreator.model.entity.User;
import com.dtp.aicodecreator.model.vo.LoginUserVO;
import com.dtp.aicodecreator.model.vo.UserVO;
import com.dtp.aicodecreator.service.UserService;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import static com.dtp.aicodecreator.constant.UserConstant.ADMIN_ROLE;

/**
 * 用户 控制层。
 *
 * @author <a href="https://github.com/penglonghu">DTP</a>
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {


    @Resource
    private UserService userService;

    /**
     * 用户注册
     *
     * @param userRegisterRequest 用户注册请求
     * @return 注册结果
     */
    @PostMapping("register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.throwIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = null;
        if (userRegisterRequest != null) {
            userAccount = userRegisterRequest.getUserAccount();
        }
        String userPassword = null;
        if (userRegisterRequest != null) {
            userPassword = userRegisterRequest.getUserPassword();
        }
        String checkPassword = null;
        if (userRegisterRequest != null) {
            checkPassword = userRegisterRequest.getCheckPassword();
        }
        long result = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录
     *
     * @param userLoginRequest 用户登录请求
     * @param request          请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 获取当前登录用户
     *
     * @param request 请求
     * @return 当前登录用户
     */
    @GetMapping("/get/login")
    @Operation(summary = "获取当前登录用户", description = "获取当前登录用户信息")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(loginUser));
    }

    /**
     * 用户注销
     *
     * @param request 请求
     * @return 注销结果
     */
    @PostMapping("/logout")
    @Operation(summary = "用户注销", description = "用户注销接口")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.userLoginOut(request);
        return ResultUtils.success(result);
    }

    /**
     * 管理员创建用户
     *
     * @param userAddRequest 用户添加请求
     * @return 新用户ID
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = ADMIN_ROLE)
    @Operation(summary = "创建用户", description = "管理员创建用户接口")
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(userAddRequest == null, ErrorCode.PARAMS_ERROR);
        long result = userService.addUser(userAddRequest);
        return ResultUtils.success(result);
    }

    /**
     * 管理员根据ID删除用户
     *
     * @param id 用户ID
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = ADMIN_ROLE)
    @Operation(summary = "删除用户", description = "管理员删除用户接口")
    public BaseResponse<Boolean> deleteUser(@RequestBody Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        boolean result = userService.deleteUserById(id);
        return ResultUtils.success(result);
    }

    /**
     * 管理员更新用户
     *
     * @param userUpdateRequest 用户更新请求
     * @return 是否更新成功
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = ADMIN_ROLE)
    @Operation(summary = "更新用户", description = "管理员更新用户接口")
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        ThrowUtils.throwIf(userUpdateRequest == null || userUpdateRequest.getId() == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.updateUserById(userUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 管理员分页获取用户列表（脱敏）
     *
     * @param userQueryRequest 查询请求
     * @return 分页用户列表
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = ADMIN_ROLE)
    @Operation(summary = "分页获取用户列表", description = "管理员分页获取脱敏用户列表")
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<UserVO> userVOPage = userService.listUserVOByPage(userQueryRequest);
        return ResultUtils.success(userVOPage);
    }

    /**
     * 根据ID获取用户（脱敏）
     *
     * @param id 用户ID
     * @return 脱敏后的用户信息
     */
    @GetMapping("/get/vo")
    @Operation(summary = "获取用户（脱敏）", description = "根据ID获取脱敏用户信息")
    public BaseResponse<UserVO> getUserVOById(@RequestParam Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        UserVO userVO = userService.getUserVOById(id);
        return ResultUtils.success(userVO);
    }

    /**
     * 管理员根据ID获取用户（未脱敏）
     *
     * @param id 用户ID
     * @return 完整用户信息
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = ADMIN_ROLE)
    @Operation(summary = "获取用户（未脱敏）", description = "管理员根据ID获取完整用户信息")
    public BaseResponse<User> getUserById(@RequestParam Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        User user = userService.getUserByIdAdmin(id);
        return ResultUtils.success(user);
    }
}
