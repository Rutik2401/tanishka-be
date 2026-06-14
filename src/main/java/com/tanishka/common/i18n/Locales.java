package com.tanishka.common.i18n;

import org.springframework.context.i18n.LocaleContextHolder;

/** Helper to resolve bilingual content for the current request locale (mr default). */
public final class Locales {

    private Locales() {}

    public static boolean isMarathi() {
        return !"en".equalsIgnoreCase(LocaleContextHolder.getLocale().getLanguage());
    }

    /** Pick the Marathi value by default; fall back to English when mr is blank, and vice-versa. */
    public static String pick(String mr, String en) {
        if (isMarathi()) {
            return (mr == null || mr.isBlank()) ? en : mr;
        }
        return (en == null || en.isBlank()) ? mr : en;
    }
}
