package com.yang.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.domain.entity.ExceptionLog;

/**
 * 异常日志业务接口
 *
 * @author yang
 */
public interface ExceptionLogService extends IService<ExceptionLog> {



    /**
     * 保存异常日志
     *
     * @param exceptionLog 异常日志信息
     */
    void saveExceptionLog(ExceptionLog exceptionLog);
}
