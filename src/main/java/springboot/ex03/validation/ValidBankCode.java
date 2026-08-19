package springboot.ex03.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Annotation for validating bank codes.
 * Ensures the bank code exists within the supported list of RikkeiPay.
 */
@Documented
@Constraint(validatedBy = BankCodeValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBankCode {
    String message() default "Mã ngân hàng nhận không hợp lệ. Chỉ chấp nhận các ngân hàng: VCB, TCB, MB, BIDV, CTG, ACB";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
