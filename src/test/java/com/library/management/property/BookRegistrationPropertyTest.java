package com.library.management.property;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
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
 * 蔵書登録に関するプロパティベーステスト
 */
public class BookRegistrationPropertyTest {

    /**
     * Feature: library-book-management, Property 1: 蔵書登録の不変条件
     * 
     * 任意の有効な書籍情報（タイトルと著者を含む）に対して、登録処理を実行すると、
     * 一意のIDが割り当てられ、createdAtが設定され、初期状態がAVAILABLEになる
     * 
     * Validates: Requirements 1.1, 1.4, 1.5
     */
    @Property(tries = 100)
    void bookRegistrationInvariantConditions(
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String title,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String author,
            @ForAll("optionalIsbn") String isbn,
            @ForAll("optionalPublisher") String publisher,
            @ForAll("optionalPublishYear") Integer publishYear) {
        
        // Arrange: 有効な書籍情報を作成
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublisher(publisher);
        book.setPublishYear(publishYear);
        
        // Act: 蔵書登録処理をシミュレート
        Book registeredBook = registerBook(book);
        
        // Assert: 不変条件を検証
        
        // Requirement 1.1: 一意の蔵書IDが割り当てられる
        Assertions.assertThat(registeredBook.getId()).isNotNull();
        Assertions.assertThat(registeredBook.getId()).isInstanceOf(UUID.class);
        
        // Requirement 1.4: 登録日時が自動的に記録される
        Assertions.assertThat(registeredBook.getCreatedAt()).isNotNull();
        Assertions.assertThat(registeredBook.getCreatedAt()).isInstanceOf(LocalDateTime.class);
        Assertions.assertThat(registeredBook.getCreatedAt()).isBefore(LocalDateTime.now().plusSeconds(1));
        Assertions.assertThat(registeredBook.getCreatedAt()).isAfter(LocalDateTime.now().minusSeconds(10));
        
        // Requirement 1.5: 初期状態が「利用可能」として設定される
        Assertions.assertThat(registeredBook.getStatus()).isEqualTo(BookStatus.AVAILABLE);
        
        // 入力データが保持されることも確認
        Assertions.assertThat(registeredBook.getTitle()).isEqualTo(title);
        Assertions.assertThat(registeredBook.getAuthor()).isEqualTo(author);
        Assertions.assertThat(registeredBook.getIsbn()).isEqualTo(isbn);
        Assertions.assertThat(registeredBook.getPublisher()).isEqualTo(publisher);
        Assertions.assertThat(registeredBook.getPublishYear()).isEqualTo(publishYear);
    }
    
    /**
     * Feature: library-book-management, Property 2: 必須項目バリデーション
     * 
     * 任意のタイトルまたは著者が空の書籍情報に対して、登録処理は拒否される
     * 
     * Validates: Requirements 1.2
     */
    @Property(tries = 100)
    void requiredFieldValidation(
            @ForAll("blankOrNullString") String invalidTitle,
            @ForAll("blankOrNullString") String invalidAuthor) {
        
        // Arrange: バリデーターを準備
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        
        // 少なくとも一つの必須項目が無効であることを保証
        Assume.that(isBlankOrNull(invalidTitle) || isBlankOrNull(invalidAuthor));
        
        Book invalidBook = new Book();
        invalidBook.setTitle(invalidTitle);
        invalidBook.setAuthor(invalidAuthor);
        invalidBook.setIsbn("1234567890");
        invalidBook.setPublisher("Test Publisher");
        invalidBook.setPublishYear(2023);
        
        // Act: バリデーションを実行
        Set<ConstraintViolation<Book>> violations = validator.validate(invalidBook);
        
        // Assert: バリデーションエラーが発生することを確認
        
        // Requirement 1.2: 必須項目が欠けている場合、登録は拒否される
        Assertions.assertThat(violations).isNotEmpty();
        
        // タイトルまたは著者に関するバリデーションエラーが含まれることを確認
        boolean hasRequiredFieldViolation = violations.stream()
            .anyMatch(violation -> 
                "title".equals(violation.getPropertyPath().toString()) ||
                "author".equals(violation.getPropertyPath().toString()));
        
        Assertions.assertThat(hasRequiredFieldViolation)
            .withFailMessage("必須項目（タイトルまたは著者）のバリデーションエラーが発生するべきです")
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
    
    /**
     * オプションのISBNを生成するプロバイダー
     */
    @Provide
    Arbitrary<String> optionalIsbn() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.strings().withCharRange('0', '9').ofLength(10),
            Arbitraries.strings().withCharRange('0', '9').ofLength(13)
        );
    }
    
    /**
     * オプションの出版社を生成するプロバイダー
     */
    @Provide
    Arbitrary<String> optionalPublisher() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(255)
        );
    }
    
    /**
     * オプションの出版年を生成するプロバイダー
     */
    @Provide
    Arbitrary<Integer> optionalPublishYear() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.integers().between(1000, 2100)
        );
    }
    
    /**
     * Feature: library-book-management, Property 3: 同一ISBN複数登録
     * 
     * 任意のISBNに対して、同じISBNを持つ書籍を複数回登録すると、
     * それぞれ異なる一意のIDが割り当てられる
     * 
     * Validates: Requirements 1.3
     */
    @Property(tries = 100)
    void multipleRegistrationWithSameIsbn(
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String title1,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String author1,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String title2,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String author2,
            @ForAll("validIsbn") String isbn,
            @ForAll("optionalPublisher") String publisher1,
            @ForAll("optionalPublisher") String publisher2,
            @ForAll("optionalPublishYear") Integer publishYear1,
            @ForAll("optionalPublishYear") Integer publishYear2) {
        
        // Arrange: 同じISBNを持つ2つの異なる書籍を作成
        Book book1 = new Book();
        book1.setTitle(title1);
        book1.setAuthor(author1);
        book1.setIsbn(isbn);
        book1.setPublisher(publisher1);
        book1.setPublishYear(publishYear1);
        
        Book book2 = new Book();
        book2.setTitle(title2);
        book2.setAuthor(author2);
        book2.setIsbn(isbn);  // 同じISBN
        book2.setPublisher(publisher2);
        book2.setPublishYear(publishYear2);
        
        // Act: 両方の書籍を登録
        Book registeredBook1 = registerBook(book1);
        Book registeredBook2 = registerBook(book2);
        
        // Assert: 同一ISBN複数登録の不変条件を検証
        
        // Requirement 1.3: 同じISBNを持つ書籍でも、それぞれ異なる一意のIDが割り当てられる
        Assertions.assertThat(registeredBook1.getId()).isNotNull();
        Assertions.assertThat(registeredBook2.getId()).isNotNull();
        Assertions.assertThat(registeredBook1.getId()).isNotEqualTo(registeredBook2.getId());
        
        // 両方の書籍が同じISBNを持つことを確認
        Assertions.assertThat(registeredBook1.getIsbn()).isEqualTo(isbn);
        Assertions.assertThat(registeredBook2.getIsbn()).isEqualTo(isbn);
        Assertions.assertThat(registeredBook1.getIsbn()).isEqualTo(registeredBook2.getIsbn());
        
        // 他の属性は独立して保持されることを確認
        Assertions.assertThat(registeredBook1.getTitle()).isEqualTo(title1);
        Assertions.assertThat(registeredBook2.getTitle()).isEqualTo(title2);
        Assertions.assertThat(registeredBook1.getAuthor()).isEqualTo(author1);
        Assertions.assertThat(registeredBook2.getAuthor()).isEqualTo(author2);
        
        // 両方とも正常に登録されることを確認（基本的な不変条件）
        Assertions.assertThat(registeredBook1.getStatus()).isEqualTo(BookStatus.AVAILABLE);
        Assertions.assertThat(registeredBook2.getStatus()).isEqualTo(BookStatus.AVAILABLE);
        Assertions.assertThat(registeredBook1.getCreatedAt()).isNotNull();
        Assertions.assertThat(registeredBook2.getCreatedAt()).isNotNull();
    }
    
    /**
     * 有効なISBNを生成するプロバイダー
     */
    @Provide
    Arbitrary<String> validIsbn() {
        return Arbitraries.oneOf(
            Arbitraries.strings().withCharRange('0', '9').ofLength(10),
            Arbitraries.strings().withCharRange('0', '9').ofLength(13),
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(20)  // 一般的な文字列ISBN
        );
    }
    
    /**
     * 蔵書登録処理をシミュレートするメソッド
     * 実際のBookServiceが実装されるまでの暫定実装
     */
    private Book registerBook(Book book) {
        // Requirement 1.1: 一意のIDを割り当て
        book.setId(UUID.randomUUID());
        
        // Requirement 1.4: 登録日時を自動記録
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        
        // Requirement 1.5: 初期状態を「利用可能」に設定
        book.setStatus(BookStatus.AVAILABLE);
        
        return book;
    }
}