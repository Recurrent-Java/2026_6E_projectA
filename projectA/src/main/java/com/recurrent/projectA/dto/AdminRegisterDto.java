package com.recurrent.projectA.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminRegisterDto {

    private String name;

    private String email;

    private String password;

    private String confirmPassword;

}