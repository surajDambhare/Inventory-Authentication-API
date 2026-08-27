package com.actions.inventory.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class TokenBlocklist {

    private final ConcurrentMap<String, Instant> blockedTokens = new ConcurrentHashMap<>();

    public void block(String tokenId, Instant expiresAt) {
        blockedTokens.put(tokenId, expiresAt);
    }

    public boolean contains(String tokenId) {
        Instant expiresAt = blockedTokens.get(tokenId);

        if (expiresAt == null) {
            return false;
        }

        if (hasExpired(expiresAt)) {
            blockedTokens.remove(tokenId, expiresAt);
            return false;
        }

        return true;
    }

    private boolean hasExpired(Instant expiresAt) {
        return expiresAt.isBefore(Instant.now());
    }
}