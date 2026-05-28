package com.example.blog.security;

import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;
import com.example.blog.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        String token = null;
        String username = null;
        String path = request.getRequestURI();
        System.out.println("请求路径: " + path + " | Header: " + header);

        // ✅ 先从 header 里取出 token
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
            System.out.println("🔍 获取到的 token: " + token);
            try {
                username = jwtUtil.getUsernameFromToken(token);
                System.out.println("🔍 从 token 解析出的用户名: " + username);
            } catch (Exception e) {
                System.out.println("Token 解析失败: " + e.getMessage());
            }
        } else {
            System.out.println("⚠️ 请求头中没有 Bearer token");
        }

        // ✅ 验证 token 并设置认证
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null && jwtUtil.validateToken(token)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(user, null, new ArrayList<>());
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("✅ 用户认证成功: " + username);
            } else {
                System.out.println("❌ 用户不存在或 token 无效");
            }
        }

        chain.doFilter(request, response);
    }
}