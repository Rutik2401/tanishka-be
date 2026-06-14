package com.tanishka.common.i18n;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Locale;

/**
 * Honors a {@code ?locale=mr|en} query override on top of the
 * {@code Accept-Language} header. Runs after locale resolution.
 */
public class LocaleQueryInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String locale = request.getParameter("locale");
        if (locale != null) {
            Locale requested = Locale.forLanguageTag(locale);
            for (Locale supported : LocaleConfig.SUPPORTED) {
                if (supported.getLanguage().equals(requested.getLanguage())) {
                    LocaleContextHolder.setLocale(supported);
                    break;
                }
            }
        }
        return true;
    }
}
