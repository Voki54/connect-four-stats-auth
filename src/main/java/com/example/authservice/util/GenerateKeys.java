package com.example.authservice.util;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;

import javax.crypto.SecretKey;

/**
 * A utility class for generating JWT secret keys.
 *
 * <p>At startup, it outputs two lines in Base64 format to the console:
 * <ul>
 *     <li>jwt.secret.access — the key for the access token</li>
 *     <li>jwt.secret.refresh — the key for the refresh token</li>
 * </ul>
 * These keys can be copied to application.properties/application.yml
 * for use in the Spring Boot application.
 *
 * <p>Important: the class is only needed for one-time key generation,
 * after which it can be removed from the production code.
 */
public class GenerateKeys {
    public static void main(String[] args) {
        SecretKey accessKey = Jwts.SIG.HS256.key().build();
        SecretKey refreshKey = Jwts.SIG.HS256.key().build();

        System.out.println("jwt.secret.access=\n" + Encoders.BASE64.encode(accessKey.getEncoded()));
        System.out.println("jwt.secret.refresh=\n" + Encoders.BASE64.encode(refreshKey.getEncoded()));
    }
}


