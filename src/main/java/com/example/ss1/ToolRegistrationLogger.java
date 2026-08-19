package com.example.ss1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class ToolRegistrationLogger implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ToolRegistrationLogger.class);
    private final ApplicationContext context;

    public ToolRegistrationLogger(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=================================================");
        log.info("CHECKING SPRING AI TOOL (FUNCTION BEAN) REGISTRATION STATUS:");
        if (context.containsBean("bankTransferTool")) {
            Object bean = context.getBean("bankTransferTool");
            log.info("Found registered Bean: 'bankTransferTool'");
            log.info("Bean type: {}", bean.getClass().getName());
            log.info("Spring AI Tool registered successfully and ready to be used by ChatClient!");
        } else {
            log.warn("Bean 'bankTransferTool' was NOT found in the application context!");
        }
        log.info("=================================================");
    }
}
