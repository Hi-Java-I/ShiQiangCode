package com.drstrong.health.third.party.service;

import java.util.Map;
import java.util.Set;

public interface AuthService {
    String getSecretByKey(String apiKey);

    Set<String> getAllowedUriPatterns(String apiKey);
}
