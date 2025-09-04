package com.example.BankingApplication.Configs;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtComponent {
    @Value("${spring.application.name}")
    private String issuer;
    @Value("${spring.application.security.token-signature}")
    private String signature;
    @Value("${spring.application.security.token-expiration-Minutes}")
    private Long expiration;

    private Key reformKey(){
        byte[] bytes = Base64.getEncoder().encode(signature.getBytes());
        return Keys.hmacShaKeyFor(bytes);
    }
    private String tokenFactory(String username){

        return Jwts.builder()
                .setSubject(username)
                .setIssuer(issuer)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000*60*expiration))
                .signWith(reformKey())
                .compact();
    }

    private Claims decompose(String token){
        return Jwts.parserBuilder()
                .setSigningKey(reformKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private <T> T get(String token, Function<Claims,T> claimsTFunction){
        Claims claims = decompose(token);
        return claimsTFunction.apply(claims);
    }

    public boolean isValid(String token) {
        if(get(token,Claims::getExpiration).before(new Date()) &&
        get(token,Claims::getIssuer).equals(issuer)){
            return true;
        }
        return false;
    }

    public String getUsername(String token) {
        return get(token,Claims::getSubject);
    }

    public String getToken(String username) {
        return tokenFactory(username);
    }
}
