package com.dress.rental.annotation;

import java.lang.annotation.*;

/**
 * 标注该注解的接口仅管理员可访问
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AdminOnly {
}
