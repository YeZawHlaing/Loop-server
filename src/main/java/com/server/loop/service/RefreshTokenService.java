package com.server.loop.service;

import com.server.loop.models.RefreshToken;
import com.server.loop.models.User;

public interface RefreshTokenService {

    public String createRefreshToken(User user);
    public RefreshToken validateAndRotate(String rawToken);
    public void revokeToken(String rawToken);
}
