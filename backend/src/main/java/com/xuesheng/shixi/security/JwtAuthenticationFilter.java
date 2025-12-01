package com.xuesheng.shixi.security;

import com.xuesheng.shixi.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Value("${jwt.header}")
    private String header;
    
    @Value("${jwt.tokenHead}")
    private String tokenHead;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String authHeader = request.getHeader(header);
        logger.debug("JWT Filter - Authorization Header: " + authHeader);
        
        if (StringUtils.hasText(authHeader) && authHeader.startsWith(tokenHead)) {
            // tokenHead是 "Bearer "（有空格），直接截取后面的token
            String token = authHeader.substring(tokenHead.length());
            logger.debug("JWT Filter - Extracted Token: " + token.substring(0, Math.min(20, token.length())) + "...");
            
            if (jwtUtils.validateToken(token)) {
                String username = jwtUtils.getUsernameFromToken(token);
                Long userId = jwtUtils.getUserIdFromToken(token);
                String roleCode = jwtUtils.getRoleCodeFromToken(token);
                
                logger.debug("JWT Filter - Username: " + username + ", UserId: " + userId + ", RoleCode: " + roleCode);
                
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // 构建权限列表
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + roleCode));
                    
                    logger.debug("JWT Filter - Authorities: " + authorities);
                    
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // 设置用户ID到request中
                    request.setAttribute("userId", userId);
                    request.setAttribute("roleCode", roleCode);
                    
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.debug("JWT Filter - Authentication set successfully");
                }
            } else {
                logger.debug("JWT Filter - Token validation failed");
            }
        } else {
            logger.debug("JWT Filter - No valid authorization header found");
        }
        
        filterChain.doFilter(request, response);
    }
}

