package com.tanishka.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tanishka.common.error.ApiError;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.i18n.MessageService;
import com.tanishka.common.web.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Renders 401 responses as the standard error envelope (localized). */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper;
    private final MessageService messages;

    public RestAuthenticationEntryPoint(ObjectMapper mapper, MessageService messages) {
        this.mapper = mapper;
        this.messages = messages;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ErrorCode code = ErrorCode.UNAUTHENTICATED;
        ApiError error = new ApiError(code.name(), "Authentication required",
                messages.get(code.messageKey()), null, null);
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getWriter(), ApiResponse.fail(error));
    }
}
