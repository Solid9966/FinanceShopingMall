package com.hanaro.common.validator;

import com.hanaro.common.validator.AccountNumberValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AccountNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAccountNumber {

    String message() default "계좌번호 형식이 올바르지 않습니다 (###-####-####)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}