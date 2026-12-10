
package com.hairstylist.salonbooking.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CsrfInterceptor implements HandlerInterceptor {

    private static final String SESSION_TOKEN = "CSRF_TOKEN";
    private static final String REQUEST_TOKEN = "_csrfToken";

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Keep existing REST API requests separate.
        if (request.getRequestURI().startsWith(
                request.getContextPath() + "/api/")) {
            return true;
        }

        HttpSession session = request.getSession(
                !"POST".equalsIgnoreCase(request.getMethod()));

        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or expired session.");
            return false;
        }

        String token = (String) session.getAttribute(SESSION_TOKEN);

        if (token == null) {
            byte[] bytes = new byte[32];
            secureRandom.nextBytes(bytes);

            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(bytes);

            session.setAttribute(SESSION_TOKEN, token);
        }

        request.setAttribute(REQUEST_TOKEN, token);

        if ("POST".equalsIgnoreCase(request.getMethod())) {

            String submittedToken = request.getParameter("_csrf");

            if (submittedToken == null
                    || !MessageDigest.isEqual(
                            token.getBytes(StandardCharsets.UTF_8),
                            submittedToken.getBytes(StandardCharsets.UTF_8))) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "CSRF validation failed. Please refresh the page.");

                return false;
            }
        }

        return true;
    }
}
