package com.tanishka.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tanishka.common.error.ApiError;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.i18n.MessageService;
import com.tanishka.common.web.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Renders 403 responses as the standard error envelope (localized). */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper mapper;
    private final MessageService messages;

    public RestAccessDeniedHandler(ObjectMapper mapper, MessageService messages) {
        this.mapper = mapper;
        this.messages = messages;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        ErrorCode code = ErrorCode.FORBIDDEN;
        ApiError error = new ApiError(code.name(), "Forbidden",
                messages.get(code.messageKey()), null, null);
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getWriter(), ApiResponse.fail(error));
    }
}
