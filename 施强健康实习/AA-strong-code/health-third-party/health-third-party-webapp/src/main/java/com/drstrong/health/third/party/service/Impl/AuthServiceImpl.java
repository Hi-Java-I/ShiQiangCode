package com.drstrong.health.third.party.service.Impl;

import com.drstrong.health.third.party.service.AuthService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public String getSecretByKey(String apiKey) {
        return null;
    }

    @Override
    public Set<String> getAllowedUriPatterns(String apiKey) {
        return null;
    }

}
