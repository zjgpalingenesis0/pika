package com.zjg.pikabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zjg.pikabackend.common.BaseResponse;
import com.zjg.pikabackend.common.ErrorCode;
import com.zjg.pikabackend.exception.BusinessException;
import com.zjg.pikabackend.model.domain.User;
import com.zjg.pikabackend.model.request.UserLoginRequest;
import com.zjg.pikabackend.model.request.UserRegisterRequest;
import com.zjg.pikabackend.service.UserService;
import com.zjg.pikabackend.utils.ResultUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static com.zjg.pikabackend.constant.UserConstant.ADMIN_ROLE;
import static com.zjg.pikabackend.constant.UserConstant.USER_LOGIN_STATE;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest){
        if (userRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入信息为空");
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        String centerCode = userRegisterRequest.getCenterCode();
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, centerCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入信息有空");
        }
        long result = userService.userRegister(userAccount, userPassword, checkPassword, centerCode);
        return ResultUtils.success(result, "用户" + result + "已成功注册");

    }

    @PostMapping("/login")
    public BaseResponse<User> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        if (userLoginRequest == null || request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入信息为空");
        }
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入信息为空");
        }
        User result = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(result, "用户成功登录");
    }
    
    @PostMapping("/logout")
    public BaseResponse<Integer> userLogout(HttpServletRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数异常");
        }
        Integer result = userService.userLogout(request);
        return ResultUtils.success(result, "用户已注销");
    }

    @GetMapping("/current")
    public BaseResponse<User> getCurrentUser(HttpServletRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数异常");
        }
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "用户未登录");
        }

        long userId = currentUser.getId();
        User user = userService.getById(userId);
        User safetyUser = userService.getSafetyUser(user);
        return ResultUtils.success(safetyUser, "已获取当前用户信息");
    }

    @GetMapping("/search")
    public BaseResponse<List<User>> searchUsers(String username, HttpServletRequest request) {
        //管理员权限校验
        if (!isAdmin(request)) {
            throw new BusinessException(ErrorCode.NOT_AUTH, "没有权限");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.like("username", username);
        }
        List<User> userList = userService.list(queryWrapper);
        List<User> result = userList.stream().map(user -> userService.getSafetyUser(user))
                .collect(Collectors.toList());

        return ResultUtils.success(result, "根据用户名查到一些相关用户");
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUser(@RequestBody long id, HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BusinessException(ErrorCode.NOT_AUTH, "没有权限");
        }
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入id不规范");
        }
        Boolean result = userService.removeById(id);
        return ResultUtils.success(result, "用户成功删除");
    }

    private boolean isAdmin(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User  currentUser = (User) userObj;
        return currentUser != null && currentUser.getUserRole() == ADMIN_ROLE;
    }
}
