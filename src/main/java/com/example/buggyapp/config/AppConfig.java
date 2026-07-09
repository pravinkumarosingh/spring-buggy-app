package com.example.buggyapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /**
     * BUG (#3b): Two beans of the same NotificationService type are declared with no
     * @Primary and no @Qualifier anywhere, and nothing distinguishes their bean names
     * from the type they satisfy. Any class that does a plain
     * "@Autowired NotificationService notificationService" will fail to start the
     * application context with a NoUniqueBeanDefinitionException as soon as more than one
     * of these beans is on the classpath (see EmployeeController, which does exactly this).
     */
    @Bean
    public NotificationService emailNotificationService() {
        return message -> System.out.println("EMAIL: " + message);
    }

    @Bean
    public NotificationService smsNotificationService() {
        return message -> System.out.println("SMS: " + message);
    }
}
