package com.solveria.core.i18n;

import java.util.Locale;
import java.util.Map;

public interface I18nMessageResolver {

    String resolve(String code, Locale locale);

    String resolve(String code, Map<String, Object> args, Locale locale);
}
