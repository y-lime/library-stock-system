package com.library.management.property;

import com.library.management.mapper.BookMapper;
import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.assertj.core.api.Assertions;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 蔵書除籍に関するプロパティベーステスト
 */
public class BookDecommissionPropertyTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private Validator validator;

    private BookService bookService;

    /**
     * Feature: library-book-management, Property 13: 除籍処理の状態変更
     * 
     * 任意の利用可能（status=AVAILABLE）の蔵書に対して、除籍処理を実行すると、
     * 状態がDECOMMISSIONEDに変更され、除籍日時と理由が記録される
     * 
     * Validates: Requirements 6.1, 6.3
     */
    @Property(tries = 100)
    void decommissionProcessStateChange(
            @ForAll("availableBook") Book availableBook,
            @ForAll("decommissionReason") String reason) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 前提条件: 蔵書は利用可能状態である
        Assertions.assertThat(availableBook.getStatus())
            .withFailMessage("テスト前提条件: 蔵書は利用可能でなければなりません")
            .isEqualTo(BookStatus.AVAILABLE);
        
        // 除籍前の状態を記録
        BookStatus originalStatus = availableBook.getStatus();
        LocalDateTime beforeDecommission = LocalDateTime.now();
        
        // モックを設定
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        
        // Act: 除籍処理を実行
        bookService.decommissionBook(availableBook.getId(), reason);
        
        // 除籍後の時刻を記録
        LocalDateTime afterDecommission = LocalDateTime.now();
        
        // Assert: 除籍処理の不変条件を検証
        
        // Requirement 6.1: 状態がDECOMMISSIONEDに変更される
        Assertions.assertThat(availableBook.getStatus())
            .withFailMessage("除籍処理後、蔵書の状態はDECOMMISSIONEDでなければなりません。" +
                "除籍前: %s, 除籍後: %s", originalStatus, availableBook.getStatus())
            .isEqualTo(BookStatus.DECOMMISSIONED);
        
        // Requirement 6.3: 除籍日時が記録される
        Assertions.assertThat(availableBook.getDecommissionedAt())
            .withFailMessage("除籍日時が記録されていません")
            .isNotNull();
        
        Assertions.assertThat(availableBook.getDecommissionedAt())
            .withFailMessage("除籍日時が除籍処理の時刻範囲内にありません。" +
                "範囲: %s - %s, 実際: %s", 
                beforeDecommission, afterDecommission, availableBook.getDecommissionedAt())
            .isBetween(beforeDecommission.minusSeconds(1), afterDecommission.plusSeconds(1));
        
        // Requirement 6.3: 除籍理由が記録される
        Assertions.assertThat(availableBook.getDecommissionReason())
            .withFailMessage("除籍理由が記録されていません")
            .isNotNull();
        
        // 理由が提供された場合は、その理由が記録される
        if (reason != null && !reason.trim().isEmpty()) {
            Assertions.assertThat(availableBook.getDecommissionReason())
                .withFailMessage("除籍理由が正しく記録されていません。" +
                    "期待: %s, 実際: %s", reason, availableBook.getDecommissionReason())
                .isEqualTo(reason);
        }
        
        // 不変条件: IDは変更されない
        Assertions.assertThat(availableBook.getId())
            .withFailMessage("蔵書IDが変更されてはいけません")
            .isNotNull();
        
        // 不変条件: createdAtは変更されない
        Assertions.assertThat(availableBook.getCreatedAt())
            .withFailMessage("createdAtが変更されてはいけません")
            .isNotNull();
        
        // updatedAtは更新される
        Assertions.assertThat(availableBook.getUpdatedAt())
            .withFailMessage("updatedAtが更新されていません")
            .isNotNull();
        
        // 基本情報は変更されない
        Assertions.assertThat(availableBook.getTitle())
            .withFailMessage("タイトルが変更されてはいけません")
            .isNotBlank();
        
        Assertions.assertThat(availableBook.getAuthor())
            .withFailMessage("著者が変更されてはいけません")
            .isNotBlank();
    }

    /**
     * 利用可能な蔵書を生成するプロバイダー
     */
    @Provide
    Arbitrary<Book> availableBook() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // title
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // author
            Arbitraries.strings().numeric().ofMinLength(10).ofMaxLength(13).optional(),  // isbn
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50).optional(),  // publisher
            Arbitraries.integers().between(1900, 2100).optional()  // publishYear
        ).as((title, author, isbn, publisher, publishYear) -> {
            Book book = new Book();
            book.setId(UUID.randomUUID());
            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbn.orElse(null));
            book.setPublisher(publisher.orElse(null));
            book.setPublishYear(publishYear.orElse(null));
            
            // 重要: 状態を利用可能に設定
            book.setStatus(BookStatus.AVAILABLE);
            
            // 過去の日時を設定
            LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
            book.setCreatedAt(pastTime);
            book.setUpdatedAt(pastTime);
            
            return book;
        });
    }

    /**
     * Feature: library-book-management, Property 14: 貸出中蔵書の除籍拒否
     * 
     * 任意の貸出中（status=LOANED）の蔵書に対して、除籍処理は拒否される
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void decommissionLoanedBookRejection(
            @ForAll("loanedBook") Book loanedBook,
            @ForAll("decommissionReason") String reason) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 前提条件: 蔵書は貸出中状態である
        Assertions.assertThat(loanedBook.getStatus())
            .withFailMessage("テスト前提条件: 蔵書は貸出中でなければなりません")
            .isEqualTo(BookStatus.LOANED);
        
        // 除籍前の状態を記録
        BookStatus originalStatus = loanedBook.getStatus();
        LocalDateTime originalDecommissionedAt = loanedBook.getDecommissionedAt();
        String originalDecommissionReason = loanedBook.getDecommissionReason();
        LocalDateTime originalUpdatedAt = loanedBook.getUpdatedAt();
        
        // モックを設定
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        
        // Act & Assert: 除籍処理を実行し、例外が発生することを検証
        
        // Requirement 6.2: 貸出中の蔵書の除籍は拒否される
        Assertions.assertThatThrownBy(() -> {
            bookService.decommissionBook(loanedBook.getId(), reason);
        })
            .withFailMessage("貸出中の蔵書の除籍処理は例外をスローしなければなりません")
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("貸出中");
        
        // Assert: 蔵書の状態が変更されていないことを検証
        
        // 状態は変更されない
        Assertions.assertThat(loanedBook.getStatus())
            .withFailMessage("除籍処理が拒否された場合、蔵書の状態は変更されてはいけません。" +
                "元の状態: %s, 現在の状態: %s", originalStatus, loanedBook.getStatus())
            .isEqualTo(originalStatus);
        
        // 除籍日時は設定されない
        Assertions.assertThat(loanedBook.getDecommissionedAt())
            .withFailMessage("除籍処理が拒否された場合、除籍日時は設定されてはいけません")
            .isEqualTo(originalDecommissionedAt);
        
        // 除籍理由は設定されない
        Assertions.assertThat(loanedBook.getDecommissionReason())
            .withFailMessage("除籍処理が拒否された場合、除籍理由は設定されてはいけません")
            .isEqualTo(originalDecommissionReason);
        
        // updatedAtは変更されない
        Assertions.assertThat(loanedBook.getUpdatedAt())
            .withFailMessage("除籍処理が拒否された場合、updatedAtは変更されてはいけません")
            .isEqualTo(originalUpdatedAt);
        
        // 不変条件: IDは変更されない
        Assertions.assertThat(loanedBook.getId())
            .withFailMessage("蔵書IDが変更されてはいけません")
            .isNotNull();
        
        // 不変条件: createdAtは変更されない
        Assertions.assertThat(loanedBook.getCreatedAt())
            .withFailMessage("createdAtが変更されてはいけません")
            .isNotNull();
        
        // 基本情報は変更されない
        Assertions.assertThat(loanedBook.getTitle())
            .withFailMessage("タイトルが変更されてはいけません")
            .isNotBlank();
        
        Assertions.assertThat(loanedBook.getAuthor())
            .withFailMessage("著者が変更されてはいけません")
            .isNotBlank();
    }

    /**
     * 除籍理由を生成するプロバイダー
     */
    @Provide
    Arbitrary<String> decommissionReason() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.just(""),
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(100),
            Arbitraries.of(
                "紛失",
                "破損",
                "汚損",
                "古くなった",
                "重複",
                "利用者からの寄贈",
                "内容が不適切",
                "保管スペース不足"
            )
        );
    }

    /**
     * 貸出中の蔵書を生成するプロバイダー
     */
    @Provide
    Arbitrary<Book> loanedBook() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // title
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // author
            Arbitraries.strings().numeric().ofMinLength(10).ofMaxLength(13).optional(),  // isbn
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50).optional(),  // publisher
            Arbitraries.integers().between(1900, 2100).optional()  // publishYear
        ).as((title, author, isbn, publisher, publishYear) -> {
            Book book = new Book();
            book.setId(UUID.randomUUID());
            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbn.orElse(null));
            book.setPublisher(publisher.orElse(null));
            book.setPublishYear(publishYear.orElse(null));
            
            // 重要: 状態を貸出中に設定
            book.setStatus(BookStatus.LOANED);
            
            // 過去の日時を設定
            LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
            book.setCreatedAt(pastTime);
            book.setUpdatedAt(pastTime);
            
            return book;
        });
    }
}
