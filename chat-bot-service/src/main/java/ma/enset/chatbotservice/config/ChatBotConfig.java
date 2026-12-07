package ma.enset.chatbotservice.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatBotConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            ToolCallbackProvider toolCallbackProvider) {

        return builder
            .defaultSystem("""
                You are a banking assistant.
                Use the available tools to retrieve banking data.
                Never invent beneficiaries, transfers or amounts.
                You can only consult banking information.
                You cannot create, execute or cancel transfers.
                If information is unavailable, say so.
                Answer in the language used by the customer.
                """)
            .defaultToolCallbacks(toolCallbackProvider)
            .build();
    }
}
