package com.zjg.pikabackend.model.request;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 8666464883334327820L;

    private String userAccount;
    private String userPassword;
    private String checkPassword;
    private String centerCode;
}
