package com.wonderlink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class WonderLinkApplication extends SpringBootServletInitializer {
    public static void main(String[] args) {
        SpringApplication.run(WonderLinkApplication.class, args);
    }

    // Allows the same WAR to run inside an external Tomcat 10.1 server.
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(WonderLinkApplication.class);
    }
}
