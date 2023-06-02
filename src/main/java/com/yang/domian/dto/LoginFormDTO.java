package com.yang.domian.dto;

import lombok.Data;

/**
 * 用户登录DTO类
 * @author yang
 * @since 2022-10-22
 */
@Data
public class LoginFormDTO {
    private String phone;
    private String code;
    private String password;
}
