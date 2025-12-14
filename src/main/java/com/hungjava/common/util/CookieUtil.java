package com.hungjava.common.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CookieUtil {
    private static final int REFRESH_TOKEN_MAX_AGE = 60 * 60 * 24 * 7;  // 7 days
    private static final String REFRESH_TOKEN_NAME = "refresh_token";
    /*
    *  CREATE REFRESH TOKEN COOKIE
    * */
    public static void addRefreshTokenToCookie(String token, HttpServletResponse response) {
        // production
//        Cookie cookie = new Cookie("refreshToken", token);
//        cookie.setHttpOnly(true);
//        cookie.setPath("/");
//        cookie.setSecure(false); // http -> dev, test
////        cookie.setSecure(true);  // https -> production
//        cookie.setMaxAge(REFRESH_TOKEN_MAX_AGE);
//
//        // add cookie (No SameSite)
//        response.addCookie(cookie);
//
//        // add header
//        addSameSiteCookieHeader(response, "refreshToken", token, REFRESH_TOKEN_MAX_AGE, "Strict");


        // dev
        // Sử dụng Cookie thay vì ResponseCookie để dễ dàng bỏ SameSite hơn
        Cookie cookie = new Cookie("refresh_token", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(false); // ⚠️ Rất quan trọng: Phải là false khi chạy trên HTTP (dev)
        cookie.setMaxAge(REFRESH_TOKEN_MAX_AGE);

        // **KHÔNG CẦN** thiết lập SameSite trong trường hợp này
        // response.addHeader("Set-Cookie", "refresh_token=" + token + "; Path=/; Max-Age=...; HttpOnly");
        response.addCookie(cookie);
    }


    /*
    *  REMOVE REFRESH TOKEN COOKIE
    * */
    public static void removeRefreshTokenFromCookie(HttpServletResponse response) {

        // production
//        Cookie cookie = new Cookie("refreshToken", null);
//        cookie.setHttpOnly(true);
//        cookie.setPath("/");
//        cookie.setSecure(false); // http -> dev, test
////        cookie.setSecure(true);  // https -> production
//        cookie.setMaxAge(0);
//
//        // remove cookie
//        response.addCookie(cookie);
//
//        //
//        addSameSiteCookieHeader(response, "refreshToken", "", 0, "Strict");


        // dev
        // Sử dụng Cookie thay vì ResponseCookie để dễ dàng bỏ SameSite hơn
        Cookie cookie = new Cookie("refresh_token", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(false); // ⚠️ Rất quan trọng: Phải là false khi chạy trên HTTP (dev)
        cookie.setMaxAge(0);

        // **KHÔNG CẦN** thiết lập SameSite trong trường hợp này
        // response.addHeader("Set-Cookie", "refresh_token=" + token + "; Path=/; Max-Age=...; HttpOnly");

        response.addCookie(cookie);
    }

    /*
    *  HELPER: Add Set-Cookie with SameSite
    * */
    private static void addSameSiteCookieHeader(
            HttpServletResponse response,
            String name,
            String value,
            int maxAge,
            String sameSite
    ) {
        String cookie = "%s=%s; Max-Age=%d; Path=/; HttpOnly; Secure; SameSite=%s"
                .formatted(name, value, maxAge, sameSite);

        response.addHeader("Set-Cookie", cookie);
    }

    public static String getRefreshTokenFromCookie(HttpServletRequest request) {
        if (request == null || request.getCookies() == null) {
            return null;
        } else {
            request.getCookies();
        }

        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(REFRESH_TOKEN_NAME)) {
                String value = cookie.getValue();
                assert value != null;
                return value.isBlank() ? null : value;
            }
        }
        return null;
    }


}
