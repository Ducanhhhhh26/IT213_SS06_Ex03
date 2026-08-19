package springboot.ex03.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Set;

/**
 * Validator implementation for ValidBankCode annotation.
 * Validates against a set of supported bank codes in RikkeiPay.
 */
public class BankCodeValidator implements ConstraintValidator<ValidBankCode, String> {
    
    // Pre-defined set of valid and supported Vietnamese bank codes
    private static final Set<String> VALID_BANK_CODES = Set.of(
        "VCB",  // Vietcombank
        "TCB",  // Techcombank
        "MB",   // MB Bank
        "BIDV", // BIDV
        "CTG",  // VietinBank
        "ACB"   // ACB Bank
    );

    @Override
    public void initialize(ValidBankCode constraintAnnotation) {
        // Initialization if needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // If the field is null or empty, let @NotBlank or @NotNull handle it.
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        
        return VALID_BANK_CODES.contains(value.trim().toUpperCase());
    }
}
