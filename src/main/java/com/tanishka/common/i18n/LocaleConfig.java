package com.tanishka.common.i18n;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Locale resolution: read {@code Accept-Language}, restrict to supported
 * locales, default to Marathi. A {@code ?locale=} override is applied by
 * {@link LocaleQueryInterceptor} (registered in WebConfig).
 */
@Configuration
public class LocaleConfig {

    public static final Locale MARATHI = Locale.forLanguageTag("mr");
    public static final Locale ENGLISH = Locale.ENGLISH;
    public static final List<Locale> SUPPORTED = List.of(MARATHI, ENGLISH);

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(SUPPORTED);
        resolver.setDefaultLocale(MARATHI);
        return resolver;
    }
}
