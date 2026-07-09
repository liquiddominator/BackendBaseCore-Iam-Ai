package com.solveria.core.i18n;

import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;

public class DefaultI18nMessageResolver implements I18nMessageResolver {

    private final MessageSource messageSource;
    private final CoreI18nProperties properties;

    public DefaultI18nMessageResolver(MessageSource messageSource, CoreI18nProperties properties) {
        this.messageSource = messageSource;
        this.properties = properties;
    }

    @Override
    public String resolve(String code, Locale locale) {
        return resolve(code, Map.of(), locale);
    }

    @Override
    public String resolve(String code, Map<String, Object> args, Locale locale) {
        Locale resolvedLocale = locale != null ? locale : properties.getDefaultLocale();
        String pattern = getPattern(code, resolvedLocale);
        return replaceNamedArgs(pattern, args);
    }

    private String getPattern(String code, Locale locale) {
        try {
            return messageSource.getMessage(code, null, locale);
        } catch (NoSuchMessageException ex) {
            try {
                return messageSource.getMessage(code, null, properties.getDefaultLocale());
            } catch (NoSuchMessageException fallbackEx) {
                return code;
            }
        }
    }

    private String replaceNamedArgs(String pattern, Map<String, Object> args) {
        String resolved = pattern;
        for (Map.Entry<String, Object> entry : args.entrySet()) {
            resolved =
                    resolved.replace(
                            "{" + entry.getKey() + "}",
                            entry.getValue() != null ? entry.getValue().toString() : "");
        }
        return resolved;
    }
}
