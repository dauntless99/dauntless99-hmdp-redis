package com.yang.domian.dto;

import lombok.Data;

import java.util.List;

/**
 * 用于封装滚动箱的类型数据
 *
 * @author yang
 * @since 2022-10-22
 */
@Data
public class ScrollResult {
    private List<?> list;
    private Long minTime;
    private Integer offset;
}
