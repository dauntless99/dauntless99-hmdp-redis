package com.yang.domain.dto;

import lombok.Data;
/**
 * <p>
 * redis幂等性结果值
 * </p>
 * @author yang
 * @date 2023/8/17
 */
@Data
public class IdempotentResult<T> {
    private Header header;

    private T body;
}

@Data
class Header{
    private String token;
}

@Data
class Order{
    String orderNo;
}