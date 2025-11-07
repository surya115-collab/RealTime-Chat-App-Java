package com.chatapp.chat_backend.security;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.chatapp.chat_backend.entity.User;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;
    private static final long expiration_duration=1000*60*60*10; //10 hours duration

    public String generateToken(User user){
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("username",user.getUsername())
                .claim("role",user.getRole())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+expiration_duration))
                .signWith(getSignKey(),SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token){
        try{
            Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token);
            return true;
        }
        catch(JwtException e){
            return false;
        }
    }

    public String extractEmail(String token){
        return Jwts.parserBuilder().setSigningKey(getSignKey()).build()
        .parseClaimsJws(token)
        .getBody()
        .getSubject();
    }

    public Key getSignKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }
}
