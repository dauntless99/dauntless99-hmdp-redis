package com.yang.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yang.mapper.ExceptionLogMapper;
import com.yang.mapper.OperationLogMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class LogOperations {

    @Resource
    private OperationLogMapper operationLogMapper;
    @Resource
    private ExceptionLogMapper exceptionLogMapper;

    @Scheduled(cron = "0 0 0 */7 * ?")
    public void operationalLogDispose(){
       //每隔七天清空一次数据库中已经阅读过的的操作信息
       operationLogMapper.delete(new LambdaQueryWrapper<>(null));
    }

    @Scheduled(cron = "0 0 0 */7 * ?")
    public void exceptionLogDispose(){
        exceptionLogMapper.delete(new LambdaQueryWrapper<>(null));
    }
}
