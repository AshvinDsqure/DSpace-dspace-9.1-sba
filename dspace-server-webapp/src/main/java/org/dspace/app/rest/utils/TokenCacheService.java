/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.utils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenCacheService {

    private static class TokenData {
        UUID bitstreamUuid;
        long expiryTime;
    }

    private final Map<String, TokenData> cache = new ConcurrentHashMap<>();

    // 🔐 Generate + store
    public String generate(UUID uuid) {
        String token = UUID.randomUUID().toString();

        TokenData data = new TokenData();
        data.bitstreamUuid = uuid;
        //data.expiryTime = System.currentTimeMillis() + (5 * 60 * 1000); // 5 min
        data.expiryTime = System.currentTimeMillis() + (8 * 1000);
        //data.ip = ip;
        cache.put(token, data);
        return token;
    }

    // 🔐 Validate + remove (one-time)
    public TokenData validateAndRemove(String token, UUID uuid) {
        TokenData data = cache.get(token);

        if (data == null) {
            throw new RuntimeException("Invalid token");
        }

        if (System.currentTimeMillis() > data.expiryTime) {
            cache.remove(token);
            throw new RuntimeException("Token expired");
        }

        if (!data.bitstreamUuid.equals(uuid)) {
            throw new RuntimeException("Invalid file access");
        }

//        if (data.ip != null && !data.ip.equals(ip)) {
//            throw new RuntimeException("IP mismatch");
//        }
        System.out.println("Token valid for bitstream UUID: " + data.bitstreamUuid.toString());
        cache.remove(token); // 🔥 one-time use
        return data;
    }
}