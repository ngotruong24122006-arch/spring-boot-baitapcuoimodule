package com.example.baicuoimodule.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access-expiration}")
    private Long accessExpiration;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    public String genarateToken(String username){
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessExpiration)))
                .signWith(key)
                .compact();
    }

    public boolean validToken(String token){
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        try{
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        }catch (UnsupportedJwtException e){
            throw new JwtException("Hệ thống không hỗ trợ bảo mật với jwt "+e.getMessage());
        }catch (ExpiredJwtException e){
            throw new JwtException("Token hết hạn "+e.getMessage());
        }catch (MalformedJwtException e){
            throw new JwtException("Chuỗi token không đúng "+e.getMessage());
        }catch (JwtException e){
            throw new JwtException("Lỗi xử lý token "+e.getMessage());
        }catch (Exception e){
            throw new JwtException("Có lỗi xảy ra "+e.getMessage());
        }
    }

    public String getUsernameFromToken(String token){
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }


}
