package com.nuaa.uav.fpm.filter;

import com.nuaa.uav.fpm.service.TokenService;
import com.nuaa.uav.fpm.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;
import com.nuaa.uav.fpm.security.AuthenticatedUser;

import java.io.IOException;
import java.util.ArrayList;

/**
 * JWT认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenService tokenService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        // 仅登录和注册接口不需要Token验证，其他认证接口仍需要从JWT中恢复当前用户
        String uri = request.getRequestURI();
        if (uri.equals("/api/auth/login") ||
            uri.equals("/api/auth/register") ||
            uri.startsWith("/swagger-ui") || 
            uri.startsWith("/v3/api-docs") ||
            uri.equals("/swagger-ui.html") ||
            uri.startsWith("/api/avatar") ||
            uri.startsWith("/api/monitor") ||
            uri.startsWith("/api/simulation")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 从请求头中获取Token
        String authHeader = request.getHeader("Authorization");

        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        } else {
            // EventSource 无法设置自定义头，允许从查询参数中获取 token（例如 /stream?token=...）
            String paramToken = request.getParameter("token");
            if (paramToken != null && !paramToken.isBlank()) {
                token = paramToken;
            }
        }
        
        // 如果仍然没有token，尝试从 Cookie 中读取（方便浏览器自动携带）
        if (token == null) {
            var cookies = request.getCookies();
            if (cookies != null) {
                for (jakarta.servlet.http.Cookie c : cookies) {
                    if ("token".equals(c.getName()) || "Authorization".equalsIgnoreCase(c.getName())) {
                        String v = c.getValue();
                        if (v != null && !v.isBlank()) {
                            // 支持存储完整的 Bearer 前缀或纯 token
                            if (v.startsWith("Bearer ")) {
                                token = v.substring(7);
                            } else {
                                token = v;
                            }
                            break;
                        }
                    }
                }
            }
        }
        
        if (token != null) {
            
            try {
                // 验证Token
                if (jwtUtil.validateToken(token)) {
                    // 从 Token中获取用户信息
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    String username = jwtUtil.getUsernameFromToken(token);
                    String role = jwtUtil.getRoleFromToken(token);
                                
                    // 验证Redis中的Token是否匹配（防止Token被盗用）
                    if (!tokenService.isTokenValid(userId, token)) {
                        logger.warn("Token不在Redis中，可能已过期或被注销");
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":401,\"message\":\"Token已失效，请重新登录\"}");
                        return;
                    }
                                
                    // 创建认证对象，principal 包含 userId、username 和 role，方便控制器直接取出
                    AuthenticatedUser principal = new AuthenticatedUser(userId, username, role);
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(principal, null, new ArrayList<>());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                                
                    // 设置到Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    // Token无效，返回401
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
                    return;
                }
            } catch (Exception e) {
                // Token无效，返回401
                logger.error("JWT认证失败: " + e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"认证失败\"}");
                return;
            }
        } else {
            // 没有Token，返回401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未提供认证信息\"}");
            return;
        }
        
        // 继续过滤链
        filterChain.doFilter(request, response);
    }
}
