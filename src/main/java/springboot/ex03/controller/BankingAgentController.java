package springboot.ex03.controller;

import jakarta.validation.Validator;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springboot.ex03.config.BankTransferTool;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;
    private final Validator validator;

    public BankingAgentController(ChatClient.Builder chatClientBuilder, Validator validator) {
        this.validator = validator;
        // Build the ChatClient with a default system prompt to instruct the AI assistant
        this.chatClient = chatClientBuilder
                .defaultSystem("Bạn là một trợ lý ảo ngân hàng RikkeiPay chuyên nghiệp và thân thiện. " +
                        "Khi người dùng yêu cầu thực hiện giao dịch chuyển khoản ngân hàng, hãy sử dụng công cụ 'bankTransferTool' để thực hiện. " +
                        "Hãy trích xuất đầy đủ và chính xác các thông tin chuyển khoản từ yêu cầu của người dùng, bao gồm: " +
                        "1. senderAccountId (mã tài khoản người gửi - ví dụ: ACC-123) " +
                        "2. receiverAccountNumber (số tài khoản người nhận - ví dụ: 987654321) " +
                        "3. bankCode (mã ngân hàng nhận - chỉ chấp nhận VCB, TCB, MB, BIDV, CTG, ACB; nếu người dùng ghi dạng text như Vietcombank thì hãy tự động chuyển đổi sang VCB) " +
                        "4. amount (số tiền chuyển - ví dụ: 500000) " +
                        "5. description (nội dung chuyển tiền - ví dụ: trả tiền ăn). " +
                        "Nếu người dùng chưa cung cấp đủ thông tin bắt buộc, hãy chủ động hỏi lại để thu thập đủ trước khi gọi công cụ. " +
                        "Sau khi công cụ 'bankTransferTool' được gọi và trả về kết quả, hãy thông báo lại kết quả giao dịch đó một cách ngắn gọn, rõ ràng và chuyên nghiệp.")
                .build();
    }

    /**
     * Endpoint to interact with the banking virtual assistant.
     * Triggers the bankTransferTool automatically when transaction details are provided.
     *
     * @param prompt User's natural language request.
     * @return JSON response with input prompt, status, and AI's answer.
     */
    @GetMapping("/chat")
    public Map<String, Object> chat(@RequestParam("prompt") String prompt) {
        try {
            // Instantiate a raw, unproxied tool class instance to ensure @Tool annotations are visible to Spring AI
            BankTransferTool rawTool = new BankTransferTool(validator);

            // Send the prompt to LLM and bind the tool
            String aiResponse = this.chatClient.prompt()
                    .user(prompt)
                    .tools(rawTool)
                    .call()
                    .content();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("prompt", prompt);
            response.put("status", "SUCCESS");
            response.put("response", aiResponse);
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("prompt", prompt);
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return response;
        }
    }
}
