package com.yang.annotation;

import java.lang.annotation.*;

/**
 * <p>
 * 操作日志记录注解
 * </p>
 * @author yang
 * @date 2023/6/25
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OptLogger {

    /** todo 周宇辉 1
     * @return 操作描述
     */
    String value() default "";

}
