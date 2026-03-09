package com.demo.modules.commoncore.utils;

import com.demo.modules.commoncore.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.security.SignatureException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtConfig jwtConfig;
    private Key signingKey;

    @PostConstruct
    protected void init() {
        byte[] keyBytes = jwtConfig.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /** 生成访问令牌 */
    public String generateAccessToken(Long userId,String username,Long hotelId,List<String> role,List<String> permissions) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getAccessTokenExpiration());

        // 1. 创建 Claims（自定义载荷）
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId",userId);         // 放入用户ID，方便后续业务直接获取
        claims.put("hotelId", hotelId); // 核心：存入所属酒店ID
        claims.put("role", role);       // 核心：存入角色，方便 AOP 快速判断是否为超级管理员
        claims.put("permissions", permissions);    // 放入权限列表，减轻 Redis 或数据库压力

        // 2. 构建 JWT
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)   // 设置用户名
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey,SignatureAlgorithm.HS256)
                .compact();
    }


    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(signingKey) // 这里的 key 必须与生成 Token 时的 key 一致
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {

            log.error("JWT 已过期: {}", e.getMessage());
            // 如果你想在网关层做特殊处理，可以重新抛出
            throw e;
        } catch (Exception e) {
            // 打印原始字符串的十六进制，看看是不是真的被压缩了
            log.error("致命错误！解析失败。原始Token前10位文本: {}", token.substring(0, Math.min(10, token.length())));
            log.error("解析异常详情: ", e);
            return null;
        }
    }


    /** 从令牌中获取用户名 */
    public String getUsernameFromAccessToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

}