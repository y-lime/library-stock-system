package com.library.management.property;

import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import net.jqwik.api.*;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.StringLength;
import org.assertj.core.api.Assertions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * 利用者登録に関するプロパティベーステスト
 */
public class PatronRegistrationPropertyTest {

    /**
     * Feature: library-book-management, Property 32: 利用者必須項目バリデーション
     * 
     * 任意の氏名または連絡先が空の利用者情報に対して、登録処理は拒否される
     * 
     * Validates: Requirements 9.2
     */
    @Property(tries = 100)
    void patronRequiredFieldValidation(
            @ForAll("blankOrNullString") String invalidName,
            @ForAll("blankOrNullString") String invalidContact) {
        
        // Arrange: バリデーターを準備
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        
        // 少なくとも一つの必須項目が無効であることを保証
        Assume.that(isBlankOrNull(invalidName) || isBlankOrNull(invalidContact));
        
        Patron invalidPatron = new Patron();
        invalidPatron.setName(invalidName);
        invalidPatron.setContact(invalidContact);
        invalidPatron.setAddress("Test Address");
        
        // Act: バリデーションを実行
        Set<ConstraintViolation<Patron>> violations = validator.validate(invalidPatron);
        
        // Assert: バリデーションエラーが発生することを確認
        
        // Requirement 9.2: 必須項目（氏名、連絡先）が欠けている場合、登録は拒否される
        Assertions.assertThat(violations).isNotEmpty();
        
        // 氏名または連絡先に関するバリデーションエラーが含まれることを確認
        boolean hasRequiredFieldViolation = violations.stream()
            .anyMatch(violation -> 
                "name".equals(violation.getPropertyPath().toString()) ||
                "contact".equals(violation.getPropertyPath().toString()));
        
        Assertions.assertThat(hasRequiredFieldViolation)
            .withFailMessage("必須項目（氏名または連絡先）のバリデーションエラーが発生するべきです")
            .isTrue();
        
        // エラーメッセージが適切に設定されていることを確認
        boolean hasNotBlankMessage = violations.stream()
            .anyMatch(violation -> 
                violation.getMessage().contains("必須") || 
                violation.getMessage().contains("空白") ||
                violation.getMessage().contains("NotBlank"));
        
        Assertions.assertThat(hasNotBlankMessage)
            .withFailMessage("適切なエラーメッセージが表示されるべきです")
            .isTrue();
    }
    
    /**
     * 空白またはnullの文字列を生成するプロバイダー
     */
    @Provide
    Arbitrary<String> blankOrNullString() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.just(""),
            Arbitraries.just("   "),  // 空白のみ
            Arbitraries.just("\t"),   // タブ
            Arbitraries.just("\n"),   // 改行
            Arbitraries.just(" \t \n ") // 混合空白
        );
    }
    
    /**
     * 文字列が空白またはnullかどうかを判定するヘルパーメソッド
     */
    private boolean isBlankOrNull(String str) {
        return str == null || str.trim().isEmpty();
    }
}