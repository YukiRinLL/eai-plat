package com.eaiextend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 
 * 提供 Token 的生成、解析和验证功能
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret:default-secret-key-for-eai-extend-12345678}")
    private String secret;

    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    public Map<String, Object> generateToken(String username) {
        Map<String, Object> res = new HashMap<>();
        long expirationMs = System.currentTimeMillis() + expiration;
        String accessToken = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(expirationMs))
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
        res.put("accessToken", accessToken);
        res.put("exp", expirationMs);
        return res;
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}