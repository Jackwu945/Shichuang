package com.cherrysigma.practise.config;

import com.cherrysigma.practise.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cherrysigma.practise.vo.ResultVO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String header = request.getHeader("Authorization");
//
//        if (header == null || !header.startsWith("Bearer ")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        try {
//            String token = header.substring(7);
//            JwtUtil.Claims claims = JwtUtil.validateToken(token);
//
//            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
//                    claims.getUserId(),
//                    null,
//                    Collections.singleton(new SimpleGrantedAuthority("ROLE_" + claims.getRole()))
//            );
//
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//            filterChain.doFilter(request, response);
//        } catch (Exception e) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.setContentType("application/json");
//            ResultVO<?> error = ResultVO.fail("Invalid or expired token");
//            response.getWriter().write(objectMapper.writeValueAsString(error));
//        }
//    }
private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // 对所有请求都输出日志
        System.out.println("==========================================");
        System.out.println("=== JWT过滤器处理请求: " + method + " " + requestURI + " ===");
        System.out.println("==========================================");

        logger.info("=== JWT过滤器处理请求: {} {} ===", method, requestURI);

        String header = request.getHeader("Authorization");
        System.out.println("Authorization头: " + (header != null ? "Bearer " + header.substring(7, Math.min(header.length(), 20)) + "..." : "null"));
        logger.info("Authorization头: {}", header != null ? "Bearer " + header.substring(7, Math.min(header.length(), 20)) + "..." : "null");

        if (header == null || !header.startsWith("Bearer ")) {
            System.out.println("没有Authorization头或格式不正确，继续处理请求");
            logger.info("没有Authorization头或格式不正确，继续处理请求");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = header.substring(7);
            System.out.println("开始验证JWT token");
            logger.info("开始验证JWT token");

            JwtUtil.Claims claims = JwtUtil.validateToken(token);
            System.out.println("JWT验证成功 - 用户ID: " + claims.getUserId() + ", 用户名: " + claims.getUsername() + ", 角色: " + claims.getRole());
            logger.info("JWT验证成功 - 用户ID: {}, 用户名: {}, 角色: {}",
                    claims.getUserId(), claims.getUsername(), claims.getRole());

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    claims.getUserId(),
                    null,
                    Collections.singleton(new SimpleGrantedAuthority("ROLE_" + claims.getRole().toUpperCase()))
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("认证信息已设置到SecurityContext");
            logger.info("认证信息已设置到SecurityContext");

            System.out.println("继续处理请求...");
            filterChain.doFilter(request, response);
            System.out.println("请求处理完成");

        } catch (Exception e) {
            System.err.println("JWT验证失败: " + e.getMessage());
            e.printStackTrace();
            logger.error("JWT验证失败: {}", e.getMessage(), e);

            // 返回403而不是401，因为前端显示的是403
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            ResultVO<?> error = ResultVO.fail("JWT验证失败: " + e.getMessage(), errors);
            response.getWriter().write(objectMapper.writeValueAsString(error));
            return;
        }
    }
}