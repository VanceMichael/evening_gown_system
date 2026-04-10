package com.dress.rental.interceptor;

import com.dress.rental.common.Constants;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.util.JwtUtil;
import com.dress.rental.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 认证拦截器
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * 仅 GET 方法免认证的路径（同时支持其他方法的鉴权请求）
     */
    private static final List<String> GET_ONLY_PUBLIC_PATHS = Arrays.asList(
            "/api/dress/{id}"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (isGetOnlyPublicEndpoint(request)) {
            tryParseToken(request);
            return true;
        }

        String token = request.getHeader(Constants.Token.HEADER);

        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "请先登录");
        }

        // 去除 Bearer 前缀
        if (token.startsWith(Constants.Token.PREFIX)) {
            token = token.substring(Constants.Token.PREFIX.length());
        }

        try {
            if (jwtUtil.isTokenExpired(token)) {
                throw new BusinessException(401, "登录已过期，请重新登录");
            }

            try {
                Boolean isBlacklisted = redisTemplate.hasKey(Constants.RedisKey.TOKEN_BLACKLIST + token);
                if (Boolean.TRUE.equals(isBlacklisted)) {
                    throw new BusinessException(401, "登录凭证已失效，请重新登录");
                }
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                log.warn("Redis 不可用，跳过 Token 黑名单检查: {}", e.getMessage());
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            Integer role = jwtUtil.getRoleFromToken(token);

            // 设置用户上下文
            UserContext.setUserId(userId);
            UserContext.setUsername(username);
            UserContext.setRole(role);

            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Token 解析失败", e);
            throw new BusinessException(401, "无效的登录凭证");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 判断是否为仅 GET 方法公开的端点
     */
    private boolean isGetOnlyPublicEndpoint(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI();
        return GET_ONLY_PUBLIC_PATHS.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    /**
     * 尝试从请求中解析用户信息（用于公开路径但仍携带token的请求）
     * 不强制要求登录，解析失败时静默处理
     */
    public void tryParseToken(HttpServletRequest request) {
        String token = request.getHeader(Constants.Token.HEADER);
        if (!StringUtils.hasText(token)) {
            return;
        }

        if (token.startsWith(Constants.Token.PREFIX)) {
            token = token.substring(Constants.Token.PREFIX.length());
        }

        try {
            if (!jwtUtil.isTokenExpired(token)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                Integer role = jwtUtil.getRoleFromToken(token);

                UserContext.setUserId(userId);
                UserContext.setUsername(username);
                UserContext.setRole(role);
            }
        } catch (Exception e) {
            log.debug("可选 Token 解析失败: {}", e.getMessage());
        }
    }
}
