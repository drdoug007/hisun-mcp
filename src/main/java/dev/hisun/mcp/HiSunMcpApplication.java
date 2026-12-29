package dev.hisun.mcp;

import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;

@SpringBootApplication
public class HiSunMcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(HiSunMcpApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider hisunToolCallbackProvider(HiSunTools tools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build();
    }
}