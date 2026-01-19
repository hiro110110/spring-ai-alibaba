package com.shuanghua.ai.alibaba;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.boot.web.context.ConfigurableWebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class ApplicationContextHolder implements SpringApplicationRunListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationContextInitializer.class);

    private static ApplicationContext context;

    public ApplicationContextHolder(SpringApplication application, String[] args) {

    }

    @Override
    public void contextLoaded(ConfigurableApplicationContext context) {
        if (context instanceof ConfigurableWebServerApplicationContext) {
            ApplicationContextHolder.context = context;
            LOGGER.info("ApplicationContextHolder initialized.");
        }
    }

    public static ApplicationContext get() {
        return context;
    }

}
