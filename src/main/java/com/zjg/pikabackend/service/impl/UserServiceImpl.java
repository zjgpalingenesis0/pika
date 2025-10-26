package com.zjg.pikabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zjg.pikabackend.common.ErrorCode;
import com.zjg.pikabackend.exception.BusinessException;
import com.zjg.pikabackend.model.domain.User;
import com.zjg.pikabackend.service.UserService;
import com.zjg.pikabackend.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.zjg.pikabackend.constant.UserConstant.USER_LOGIN_STATE;

/**
* @author zjg
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-10-26 15:26:45
*/
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    @Resource
    private UserMapper userMapper;

    private final static String SALT = "love";

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String centerCode) {

        //1.校验
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, centerCode)) {
            log.info("输入参数为空");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "存在输入信息为空");
        }
        if (userAccount.length() < 3) {
            log.info("账户长度小于3位");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户长度太短，小于3位");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            log.info("密码或者校验码小于8位");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码或者校验码太短，小于8位");
        }
        if (centerCode.length() > 8) {
            log.info("中心编号大于8位");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "中心编号太长，大于8位");
        }
        //账户不含特殊字符
        String validPattern = "\\pP|\\pS|\\s+";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            log.info("账户中有特殊字符");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入账户信息存在特殊字符");
        }
        //密码和校验码相同
        if (!userPassword.equals(checkPassword)) {
            log.info("密码和校验码不同");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码和验证码不相同");
        }
        //账户不能重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>();
        queryWrapper.eq("user_account", userAccount);
        long count = this.count(queryWrapper);
        if (count > 0) {
            log.info("账户已存在");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户已存在");
        }
        //中心编号不能重复
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("center_code", centerCode);
        count = this.count(queryWrapper);
        if (count > 0) {
            log.info("该编号已存在");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "中心编号已存在");
        }

        //2.加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());

        //3.插入数据
        User user =  new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setCenterCode(centerCode);

        boolean saveResult = this.save(user);
        if (!saveResult) {
            log.info("注册失败");
            throw new BusinessException(ErrorCode.SAVE_ERROR, "注册用户失败");
        }

        return user.getId();
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        //1.校验
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            log.info("输入参数为空");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "存在输入信息为空");
        }
        if (userAccount.length() < 3) {
            log.info("账户长度小于3位");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账户长度太短，小于3位");
        }
        if (userPassword.length() < 8) {
            log.info("密码或者校验码小于8位");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码或者校验码太短，小于8位");
        }
        //账户不含特殊字符
        String validPattern = "\\pP|\\pS|\\s+";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            log.info("账户中有特殊字符");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "输入账户信息存在特殊字符");
        }

        //2.加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());

        //3.校验用户信息是否正确
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_password", encryptPassword);
        queryWrapper.eq("user_account", userAccount);
        User user = userMapper.selectOne(queryWrapper);

        //4.信息脱敏
        User safetyUser = getSafetyUser(user);

        //5.记录用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE, safetyUser);

        return safetyUser;
    }

    /**
     * 用户信息脱敏
     * @param originUser  原始用户信息
     * @return 返回安全用户信息
     */
    @Override
    public User getSafetyUser(User originUser) {
        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUserAccount(originUser.getUserAccount());
        safetyUser.setUsername(originUser.getUsername());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setUserStatus(originUser.getUserStatus());
        safetyUser.setCreateTime(originUser.getCreateTime());
        safetyUser.setUserRole(originUser.getUserRole());
        safetyUser.setCenterCode(originUser.getCenterCode());
        safetyUser.setTag(originUser.getTag());
        return safetyUser;
    }

    @Override
    public int userLogout(HttpServletRequest request) {
        //移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return 1;
    }

}




