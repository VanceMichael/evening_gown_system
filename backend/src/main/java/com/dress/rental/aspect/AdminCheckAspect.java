package com.dress.rental.aspect;

import com.dress.rental.common.Constants;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.util.UserContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * 权限校验切面
 */
@Aspect
@Component
public class AdminCheckAspect {

    @Before("@annotation(com.dress.rental.annotation.AdminOnly) || @within(com.dress.rental.annotation.AdminOnly)")
    public void checkAdmin() {
        Integer role = UserContext.getRole();
        if (role == null || role < Constants.UserRole.ADMIN) {
            throw new BusinessException(403, "无权限访问");
        }
    }

    @Before("@annotation(com.dress.rental.annotation.SuperAdminOnly) || @within(com.dress.rental.annotation.SuperAdminOnly)")
    public void checkSuperAdmin() {
        Integer role = UserContext.getRole();
        if (role == null || role < Constants.UserRole.SUPER_ADMIN) {
            throw new BusinessException(403, "需要超级管理员权限");
        }
    }
}
