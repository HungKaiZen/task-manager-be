package com.hungjava.auth.service;

import com.hungjava.auth.dto.LoginRequest;
import com.hungjava.auth.dto.TokenResponse;
import com.hungjava.common.context.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    TokenResponse getAccessToken(LoginRequest loginRequest, RequestContext ctx, HttpServletResponse response);

    TokenResponse refreshAccessToken(RequestContext ctx, HttpServletRequest request, HttpServletResponse response);

    String logout(RequestContext ctx, HttpServletRequest request, HttpServletResponse response);

    String logoutAllDevices(RequestContext ctx, HttpServletRequest request, HttpServletResponse response);

    String verifyDevice(RequestContext ctx, String code, HttpServletRequest request);


}
