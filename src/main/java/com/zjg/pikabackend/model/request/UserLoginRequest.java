package com.zjg.pikabackend.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 2317899937243388478L;

    private String userAccount;
    private String userPassword;
}
