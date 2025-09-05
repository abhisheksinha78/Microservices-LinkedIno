package org.example.share_persistence.AuthDetails;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@Component
public class CustomAuthExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {


    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        String friendlyMessage = "You must be logged in to access this resource.";

        sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized", friendlyMessage, request.getRequestURI());
    }


    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        String friendlyMessage = "You do not have permission to access this resource.";

        sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
                "Forbidden", friendlyMessage, request.getRequestURI());
    }


    private void sendErrorResponse(HttpServletResponse response, int status, String error,
                                   String message, String path) throws IOException {

        response.setContentType("application/json");
        response.setStatus(status);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", status);
        errorResponse.put("error", error);
        errorResponse.put("message", message);


        new ObjectMapper().writeValue(response.getOutputStream(), errorResponse);
    }
}


