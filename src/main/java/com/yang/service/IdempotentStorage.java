package com.yang.service;
/**
 * <p>
 * redis幂等性接口
 * </p>
 * @author yang
 * @date 2023/8/17
 */
public interface IdempotentStorage {

    void save(String idempotentId);

    boolean delete(String idempotentId);
}