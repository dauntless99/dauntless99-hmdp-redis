package com.yang.aspect;

import com.yang.annotation.Idempotent;
import com.yang.domain.dto.IdempotentResult;
import com.yang.service.impl.RedisIdempotentStorage;
import com.yang.utils.AopUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * <p>
 * 幂等性切面类
 * </p>
 * @author yang
 * @date 2023/8/17
 */
@Aspect
@Component
public class IdempotentAspect {

    @Resource
    private RedisIdempotentStorage redisIdempotentStorage;


    @Pointcut("@annotation(com.yang.annotation.Idempotent)")
    public void idempotent() {
    }

    @Around("idempotent()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Idempotent idempotent = method.getAnnotation(Idempotent.class);

        String field = idempotent.field();
        String name = idempotent.name();
        Class clazzType = idempotent.type();

        String token = "";

        Object object = clazzType.newInstance();
        Map<String, Object> paramValue = AopUtils.getParamValue(joinPoint);

        if (object instanceof IdempotentResult){
            IdempotentResult idempotentResult = (IdempotentResult) paramValue.get(name);
            token = String.valueOf(AopUtils.getFieldValue(idempotentResult.getHeader(), field));
        }


        if (redisIdempotentStorage.delete(token)) {
            return joinPoint.proceed();
        }

        return "重复请求";
    }
}
