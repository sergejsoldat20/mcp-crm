package zurich.mcpclient;

import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.stream.Stream;

@SpringBootApplication
public class McpClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpClientApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(SyncMcpToolCallbackProvider toolCallbackProvider) {
        return args -> {
            ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();
            Stream.of(toolCallbacks).forEach(toolCallback -> {
                System.out.println(toolCallback.toString());
            });
            // Find and invoke search_customers_by_name tool
            ToolCallback searchTool = Stream.of(toolCallbacks)
                    .filter(t -> t.getToolDefinition().name().equals("search_customers_by_name"))
                    .findFirst()
                    .orElseThrow();

            String result = searchTool.call("{\"name\": \"John\"}");
            System.out.println(result);
        };
    }

}
