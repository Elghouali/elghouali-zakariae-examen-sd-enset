package ma.enset.chatbotservice.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatBotController {

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolProvider;

    public ChatBotController(
            ChatClient chatClient,
            ToolCallbackProvider toolProvider) {

        this.chatClient = chatClient;
        this.toolProvider = toolProvider;
    }

    public record ChatRequest(String message) {}

    @PostMapping
    public Map<String, String> chat(
            @RequestBody ChatRequest request) {

        if (request.message() == null ||
            request.message().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Message is required");
        }

        String response = chatClient.prompt()
            .user(request.message())
            .call()
            .content();

        return Map.of("response",
            response == null ? "" : response);
    }

    @GetMapping("/tools")
    public List<String> getAvailableTools() {

        return Arrays.stream(
                toolProvider.getToolCallbacks())
            .map(tool ->
                tool.getToolDefinition().name())
            .toList();
    }
}
