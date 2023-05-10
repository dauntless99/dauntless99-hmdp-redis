package com.yang.dto;

import lombok.Data;

/**
 * <p>
 *  用户登录信息DTO
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
@Data
public class LoginFormDTO {
    private String phone;
    private String code;
    private String password;
}
