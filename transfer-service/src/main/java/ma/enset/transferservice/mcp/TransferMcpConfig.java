package ma.enset.transferservice.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransferMcpConfig {

    @Bean
    public ToolCallbackProvider transferToolProvider(
            TransferMcpTools tools) {

        return MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build();
    }
}
