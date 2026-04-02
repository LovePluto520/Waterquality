package com.ocean.waterquality.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;

public class JWTUtils {
    private static final String SECRET = "waterqualitysystemsecretkey";
    private static final long EXPIRATION = 86400000; // 24小时

    public static String generateToken(String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION);

        return JWT.create()
                .withSubject(username)
                .withExpiresAt(expiration)
                .withIssuedAt(now)
                .sign(Algorithm.HMAC256(SECRET));
    }

    public static String validateToken(String token) {
        try {
            DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET))
                    .build()
                    .verify(token);
            return decodedJWT.getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}