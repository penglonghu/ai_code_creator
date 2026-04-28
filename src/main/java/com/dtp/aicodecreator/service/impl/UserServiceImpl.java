package com.dtp.aicodecreator.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.dtp.aicodecreator.exception.BusinessException;
import com.dtp.aicodecreator.exception.ErrorCode;
import com.dtp.aicodecreator.model.dto.UserAddRequest;
import com.dtp.aicodecreator.model.dto.UserQueryRequest;
import com.dtp.aicodecreator.model.dto.UserUpdateRequest;
import com.dtp.aicodecreator.model.entity.User;
import com.dtp.aicodecreator.mapper.UserMapper;
import com.dtp.aicodecreator.model.enums.UserRoleEnum;
import com.dtp.aicodecreator.model.vo.LoginUserVO;
import com.dtp.aicodecreator.model.vo.UserVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.dtp.aicodecreator.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.dtp.aicodecreator.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户 服务层实现。
 *
 * @author <a href="https://github.com/penglonghu">DTP</a>
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        // 1. 校验
        if (userAccount == null || userPassword == null || checkPassword == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号长度不能小于4");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不能小于8");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        // 2. 账户不能重复
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        if (count(queryWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户已存在");
        }
        // 3. 加密密码
        String encryptPassword = getEncryptPassword(userPassword);
        // 4. 插入数据
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        boolean saveResult = save(user);
        if (!saveResult) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败");
        }
        return user.getId();
    }


    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StrUtil.hasBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号错误");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        // 2. 加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 查询用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = this.mapper.selectOneByQuery(queryWrapper);
        // 用户不存在
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        // 3. 记录用户的登录态
        request.getSession().setAttribute(USER_LOGIN_STATE, user);
        // 4. 获得脱敏后的用户信息
        return this.getLoginUserVO(user);
    }


    @Override
    public String getEncryptPassword(String userPassword) {
        // 盐值，混淆密码
        final String SALT = "dtp";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库查询（追求性能的话可以注释，直接返回上述结果）
        long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }


    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtil.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public boolean userLoginOut(HttpServletRequest request) {
        // 移除登录状态
        Object userobj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (userobj == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public long addUser(UserAddRequest userAddRequest) {
        // 1. 参数校验
        if (userAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        String userAccount = userAddRequest.getUserAccount();
        if (StrUtil.isBlank(userAccount)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号不能为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号长度不能小于4");
        }
        
        // 2. 检查账号是否重复
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        if (count(queryWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号已存在");
        }
        
        // 3. 校验角色
        String userRole = userAddRequest.getUserRole();
        if (StrUtil.isNotBlank(userRole)) {
            UserRoleEnum roleEnum = UserRoleEnum.getEnumByValue(userRole);
            if (roleEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "角色参数错误");
            }
        }
        
        // 4. 构建用户对象
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);
        
        // 5. 设置默认密码（账号后8位作为初始密码）
        String defaultPassword = userAccount.length() >= 8 
            ? userAccount.substring(userAccount.length() - 8) 
            : userAccount + "12345678".substring(userAccount.length());
        user.setUserPassword(getEncryptPassword(defaultPassword));
        
        // 6. 设置默认角色
        if (StrUtil.isBlank(userRole)) {
            user.setUserRole(UserRoleEnum.USER.getValue());
        }
        
        // 7. 保存用户
        boolean saveResult = save(user);
        if (!saveResult) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建用户失败");
        }
        
        return user.getId();
    }

    @Override
    public boolean deleteUserById(Long id) {
        // 1. 参数校验
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID无效");
        }
        
        // 2. 检查用户是否存在
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }
        
        // 3. 执行删除（逻辑删除）
        return removeById(id);
    }

    @Override
    public boolean updateUserById(UserUpdateRequest userUpdateRequest) {
        // 1. 参数校验
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        
        // 2. 检查用户是否存在
        Long userId = userUpdateRequest.getId();
        User oldUser = getById(userId);
        if (oldUser == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }
        
        // 3. 校验角色（如果传递了角色字段）
        if (StrUtil.isNotBlank(userUpdateRequest.getUserRole())) {
            UserRoleEnum roleEnum = UserRoleEnum.getEnumByValue(userUpdateRequest.getUserRole());
            if (roleEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "角色参数错误");
            }
        }
        
        // 4. 构建更新对象
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        
        // 5. 执行更新
        return updateById(user);
    }

    @Override
    public Page<UserVO> listUserVOByPage(UserQueryRequest userQueryRequest) {
        // 1. 参数校验
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        
        int pageNum = userQueryRequest.getPageNum();
        int pageSize = userQueryRequest.getPageSize();
        String orderBy = userQueryRequest.getOrderBy();
        String order = userQueryRequest.getOrder();
        
        // 2. 构建查询条件
        QueryWrapper queryWrapper = new QueryWrapper();
        
        // 添加查询条件
        if (userQueryRequest.getId() != null && userQueryRequest.getId() > 0) {
            queryWrapper.eq("id", userQueryRequest.getId());
        }
        if (StrUtil.isNotBlank(userQueryRequest.getUserAccount())) {
            queryWrapper.like("userAccount", userQueryRequest.getUserAccount());
        }
        if (StrUtil.isNotBlank(userQueryRequest.getUserName())) {
            queryWrapper.like("userName", userQueryRequest.getUserName());
        }
        if (StrUtil.isNotBlank(userQueryRequest.getUserRole())) {
            queryWrapper.eq("userRole", userQueryRequest.getUserRole());
        }
        
        // 3. 排序
        if (StrUtil.isNotBlank(orderBy)) {
            boolean isAsc = "asc".equalsIgnoreCase(order);
            queryWrapper.orderBy(orderBy, isAsc);
        } else {
            queryWrapper.orderBy("createTime", false);
        }
        
        // 4. 执行分页查询
        Page<User> userPage = page(new Page<>(pageNum, pageSize), queryWrapper);
        
        // 5. 转换为脱敏VO
        Page<UserVO> userVOPage = new Page<>(pageNum, pageSize);
        List<UserVO> userVOList = userPage.getRecords().stream()
                .map(this::getUserVO)
                .collect(Collectors.toList());
        userVOPage.setRecords(userVOList);
        userVOPage.setTotalRow(userPage.getTotalRow());
        
        return userVOPage;
    }

    @Override
    public UserVO getUserVOById(Long id) {
        // 1. 参数校验
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID无效");
        }
        
        // 2. 查询用户
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }
        
        // 3. 返回脱敏信息
        return getUserVO(user);
    }

    @Override
    public User getUserByIdAdmin(Long id) {
        // 1. 参数校验
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID无效");
        }
        
        // 2. 查询用户
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }
        
        // 3. 返回完整信息（包含密码等敏感字段）
        return user;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return userVO;
    }
}
