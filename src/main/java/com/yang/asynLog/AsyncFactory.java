package com.yang.asynLog;



import com.yang.domain.entity.ExceptionLog;
import com.yang.domain.entity.OperationLog;
import com.yang.service.ExceptionLogService;
import com.yang.service.OperationLogService;
import com.yang.utils.SpringUtils;
import java.util.TimerTask;

/**
 * <p>
 * 异步工厂（产生任务用）
 * </p>
 * @author yang
 * @date 2023/6/25
 */
public class AsyncFactory {

    /**
     * 记录操作日志
     *
     * @param operationLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOperation(OperationLog operationLog) {
        return new TimerTask() {
            @Override
            public void run() {
                SpringUtils.getBean(OperationLogService.class).saveOperationLog(operationLog);
            }
        };
    }

    /**
     * 记录异常日志
     *
     * @param exceptionLog 异常日志信息
     * @return 任务task
     */
    public static TimerTask recordException(ExceptionLog exceptionLog) {
        return new TimerTask() {
            @Override
            public void run() {
                SpringUtils.getBean(ExceptionLogService.class).saveExceptionLog(exceptionLog);
            }
        };
    }
}