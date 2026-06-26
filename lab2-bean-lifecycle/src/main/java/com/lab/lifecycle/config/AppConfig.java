package com.lab.lifecycle.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Cau hinh Spring thuan annotation (khong dung XML).
 * @ComponentScan quet toan bo package com.lab.lifecycle de tim @Component / @Service.
 */
@Configuration
@ComponentScan(basePackages = "com.lab.lifecycle")
public class AppConfig {
}
