package com.zjg.pikabackend.service;

import com.zjg.pikabackend.model.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;

/**
* @author zjg
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2025-10-26 15:26:45
*/
public interface UserService extends IService<User> {

    /**
     *
     * @param userAccount   账户
     * @param userPassword   密码
     * @param checkPassword   检验码
     * @param centerCode  中心编号，唯一
     * @return  新用户id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword, String centerCode);

    /**
     *
     * @param userAccount 账户
     * @param userPassword  密码
     * @param request    请求
     * @return  安全用户信息
     */
    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 用户脱敏
     * @param originUser  原始用户信息
     * @return  安全用户信息
     */
    User getSafetyUser(User originUser);

    /**
     * 用户注销
     * @param request  请求
     * @return 随便
     */
    int userLogout(HttpServletRequest request);
}
