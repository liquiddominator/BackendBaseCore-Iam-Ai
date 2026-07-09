package com.solveria.core.i18n;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

@AutoConfiguration
@ConditionalOnClass(MessageSource.class)
@EnableConfigurationProperties(CoreI18nProperties.class)
public class CoreI18nAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(MessageSource.class)
    public MessageSource messageSource(CoreI18nProperties properties) {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames(properties.getBasenames().toArray(String[]::new));
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setDefaultLocale(properties.getDefaultLocale());
        return messageSource;
    }

    @Bean
    @ConditionalOnMissingBean(I18nMessageResolver.class)
    public I18nMessageResolver i18nMessageResolver(
            MessageSource messageSource, CoreI18nProperties properties) {
        return new DefaultI18nMessageResolver(messageSource, properties);
    }

    @Bean
    @ConditionalOnMissingBean(LocaleResolver.class)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public LocaleResolver localeResolver(CoreI18nProperties properties) {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(properties.getDefaultLocale());
        resolver.setSupportedLocales(properties.getSupportedLocales());
        return resolver;
    }
}
