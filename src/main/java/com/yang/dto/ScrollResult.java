package com.yang.dto;

import lombok.Data;

import java.util.List;

/**
 * <p>
 *  滚动箱统一结果返回值处理器
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
@Data
public class ScrollResult {
    private List<?> list;
    private Long minTime;
    private Integer offset;
}
