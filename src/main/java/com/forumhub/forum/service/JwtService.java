package com.forumhub.forum.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    // Chave secreta para assinar o token (em produção, coloque no application.properties)
    private final String SECRET_KEY = "minha-chave-super-secreta-para-jwt-forum-hub-alura-2024-muito-longa";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // Token expira em 24 horas
    private final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 24h em millisegundos

    /**
     * Gera um token JWT para o usuário
     */
    public String gerarToken(Long usuarioId, String email) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION_TIME);

        return Jwts.builder()
                .setSubject(usuarioId.toString()) // ID do usuário
                .claim("email", email) // Email como claim adicional
                .setIssuedAt(now) // Data de criação
                .setExpiration(expiration) // Data de expiração
                .signWith(key, SignatureAlgorithm.HS256) // Assina com a chave
                .compact();
    }

    /**
     * Extrai o ID do usuário do token
     */
    public Long extrairUsuarioId(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return Long.valueOf(claims.getSubject());
        } catch (Exception e) {
            return null; // Token inválido
        }
    }

    /**
     * Extrai o email do token
     */
    public String extrairEmail(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.get("email", String.class);
        } catch (Exception e) {
            return null; // Token inválido
        }
    }

    /**
     * Valida se o token é válido e não expirou
     */
    public boolean validarToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Verifica se o token expirou
     */
    public boolean tokenExpirou(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true; // Se der erro, considera expirado
        }
    }
}