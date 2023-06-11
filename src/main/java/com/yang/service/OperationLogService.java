package com.yang.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.domain.entity.OperationLog;

/**
 * 操作日志业务接口
 *
 * @author yang
 */
public interface OperationLogService extends IService<OperationLog> {


    /**
     * 保存操作日志
     *
     * @param operationLog 操作日志信息
     */
    void saveOperationLog(OperationLog operationLog);
}
