package com.hungjava.auth.service;

import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.LoginRequest;
import com.hungjava.auth.presentation.dto.TokenResponse;
import com.hungjava.auth.presentation.dto.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    TokenResponse authenticateAndIssueTokens (LoginRequest loginRequest, DeviceInfo deviceInfo, HttpServletResponse response);

    TokenResponse refreshAccessToken(DeviceInfo deviceInfo, HttpServletRequest request, HttpServletResponse response);

    String logout(RequestContext ctx, HttpServletRequest request, HttpServletResponse response);

    String logoutAllDevices(RequestContext ctx, HttpServletRequest request, HttpServletResponse response);

    String verifyDevice(RequestContext ctx, String code, HttpServletRequest request);

}
