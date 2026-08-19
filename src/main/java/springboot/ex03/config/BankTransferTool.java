package springboot.ex03.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import springboot.ex03.dto.TransactionStatus;
import springboot.ex03.dto.TransferRequest;
import springboot.ex03.dto.TransferResponse;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Top-level Component representing the bank transfer tool.
 * Registers under bean name "bankTransferTool" and contains @Tool-annotated execute method.
 */
@Component("bankTransferTool")
public class BankTransferTool {

    private static final Logger log = LoggerFactory.getLogger(BankTransferTool.class);
    private static final BigDecimal SIMULATED_BALANCE = new BigDecimal("5000000");
    private final Validator validator;

    public BankTransferTool(Validator validator) {
        this.validator = validator;
    }

    /**
     * Executes the bank transfer.
     * Annotated with @Tool so that Spring AI automatically generates the tool specification and routes LLM requests here.
     */
    @Tool(description = "Execute bank transfer between accounts in RikkeiPay system. Checks sender account balance, does validation, and executes transfer. (Thực hiện chuyển khoản ngân hàng giữa các tài khoản trong hệ thống RikkeiPay. Kiểm tra số dư tài khoản nguồn, thực hiện xác thực và thực hiện chuyển khoản.)")
    public TransferResponse execute(TransferRequest request) {
        log.info("--- [Core Banking Simulation] Nhận yêu cầu giao dịch chuyển khoản ---");
        log.info("Chi tiết yêu cầu: {}", request);

        // 1. Thực hiện Programmatic Validation để đảm bảo dữ liệu đầu vào tuân thủ ràng buộc
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String errorMsg = violations.stream()
                    .map(v -> String.format("Trường '%s' - %s (Giá trị sai: [%s])", 
                            v.getPropertyPath(), v.getMessage(), v.getInvalidValue()))
                    .collect(Collectors.joining("; "));
            log.error(">>> Giao dịch THẤT BẠI do vi phạm ràng buộc dữ liệu: {}", errorMsg);
            return new TransferResponse(
                    null, 
                    TransactionStatus.FAILED, 
                    "Xác thực dữ liệu thất bại: " + errorMsg
            );
        }

        // 2. Giả lập nghiệp vụ kiểm tra số dư của Core Banking
        BigDecimal amount = request.amount();
        log.info("Kiểm tra số dư tài khoản nguồn [{}]. Số dư khả dụng hiện tại: {} VND", 
                request.senderAccountId(), SIMULATED_BALANCE);

        if (amount.compareTo(SIMULATED_BALANCE) > 0) {
            log.warn(">>> Giao dịch THẤT BẠI: Tài khoản nguồn [{}] không đủ số dư. Cần chuyển: {} VND, Số dư khả dụng: {} VND", 
                    request.senderAccountId(), amount, SIMULATED_BALANCE);
            return new TransferResponse(
                    null, 
                    TransactionStatus.FAILED, 
                    String.format("Giao dịch thất bại. Tài khoản nguồn không đủ số dư. Số dư hiện tại: %,.0f VND, Số tiền yêu cầu: %,.0f VND", 
                            SIMULATED_BALANCE.doubleValue(), amount.doubleValue())
            );
        }

        // 3. Giả lập quá trình trừ tiền thành công
        BigDecimal remainingBalance = SIMULATED_BALANCE.subtract(amount);
        String transactionId = UUID.randomUUID().toString();
        String successMessage = String.format("Chuyển khoản thành công %,.0f VND từ tài khoản %s đến tài khoản %s tại ngân hàng %s. Số dư còn lại: %,.0f VND.",
                amount.doubleValue(), request.senderAccountId(), request.receiverAccountNumber(), request.bankCode().toUpperCase(), remainingBalance.doubleValue());

        log.info(">>> Giao dịch THÀNH CÔNG! Mã giao dịch (transactionId): {}", transactionId);
        log.info("Số dư còn lại: {} VND", remainingBalance);

        return new TransferResponse(
                transactionId,
                TransactionStatus.SUCCESS,
                successMessage
        );
    }
}
