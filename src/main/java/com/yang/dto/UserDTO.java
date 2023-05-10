package com.yang.dto;

import lombok.Data;

/**
 * <p>
 * 用户DTO类
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
@Data
public class UserDTO {
    private Long id;
    private String nickName;
    private String icon;
}
