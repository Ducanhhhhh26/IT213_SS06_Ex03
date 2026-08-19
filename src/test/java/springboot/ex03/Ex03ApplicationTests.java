package springboot.ex03;

import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.chat.client.ChatClient;
import springboot.ex03.config.BankTransferTool;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class Ex03ApplicationTests {

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    @Autowired
    private Validator validator;

    @Test
    void testChatClientWithToolCalling() {
        ChatClient chatClient = chatClientBuilder
                .defaultSystem("Bạn là trợ lý RikkeiPay. Hãy dùng 'bankTransferTool' để chuyển tiền.")
                .build();

        BankTransferTool rawTool = new BankTransferTool(validator);

        String prompt = "Chuyển 500000 VND từ tài khoản ACC-123 đến tài khoản 987654321 tại Vietcombank với nội dung trả tiền ăn";
        
        String response = chatClient.prompt()
                .user(prompt)
                .tools(rawTool)
                .call()
                .content();
        
        assertNotNull(response);
        assertTrue(response.contains("thành công") || response.contains("ACC-123"));
    }
}
