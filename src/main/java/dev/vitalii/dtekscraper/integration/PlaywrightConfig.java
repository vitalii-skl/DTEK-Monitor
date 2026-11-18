package dev.vitalii.dtekscraper.integration;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Scope;

@Configuration
class PlaywrightConfig {

    @Bean(destroyMethod = "")
    Playwright playwright() {
        return Playwright
                .create();
    }

    @DependsOn("playwright")
    @Bean(destroyMethod = "")
    Browser browser(Playwright playwright) {
        return playwright
                .chromium()
                .launch(
                        new BrowserType
                                .LaunchOptions()
                                .setHeadless(true)
                );
    }

    @DependsOn("browser")
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    BrowserContext browserContext(Browser browser, BrowserProperties browserProperties) {
        return browser.newContext(
                new Browser
                        .NewContextOptions()
                        .setUserAgent(browserProperties.userAgent())
        );
    }
}
