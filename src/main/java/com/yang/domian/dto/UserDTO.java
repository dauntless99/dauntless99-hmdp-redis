package com.yang.domian.dto;

import lombok.Data;

/**
 * 封装简易类型的user信息
 *
 * @author yang
 * @since 2022-10-22
 */
@Data
public class UserDTO {
    private Long id;
    private String nickName;
    private String icon;
}
