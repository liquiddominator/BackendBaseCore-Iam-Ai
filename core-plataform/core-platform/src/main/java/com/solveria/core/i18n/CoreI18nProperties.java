package com.solveria.core.i18n;

import java.util.List;
import java.util.Locale;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "solveria.i18n")
public class CoreI18nProperties {

    private Locale defaultLocale = Locale.forLanguageTag("es");

    private List<Locale> supportedLocales =
            List.of(Locale.forLanguageTag("es"), Locale.forLanguageTag("de"));

    private List<String> basenames = List.of("i18n/messages", "core-i18n/messages");

    public Locale getDefaultLocale() {
        return defaultLocale;
    }

    public void setDefaultLocale(Locale defaultLocale) {
        this.defaultLocale = defaultLocale;
    }

    public List<Locale> getSupportedLocales() {
        return supportedLocales;
    }

    public void setSupportedLocales(List<Locale> supportedLocales) {
        this.supportedLocales = supportedLocales;
    }

    public List<String> getBasenames() {
        return basenames;
    }

    public void setBasenames(List<String> basenames) {
        this.basenames = basenames;
    }
}
