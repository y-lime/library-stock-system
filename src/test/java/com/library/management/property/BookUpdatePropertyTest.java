package com.library.management.property;

import com.library.management.mapper.BookMapper;
import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
import net.jqwik.api.*;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.StringLength;
import org.assertj.core.api.Assertions;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 蔵書更新に関するプロパティベーステスト
 */
public class BookUpdatePropertyTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private Validator validator;

    private BookService bookService;

    /**
     * Feature: library-book-management, Property 10: 蔵書更新の不変条件
     * 
     * 任意の有効な蔵書情報の変更に対して、更新処理を実行すると、
     * 変更が保存され、updatedAtが更新される
     * 
     * Validates: Requirements 5.1, 5.4
     */
    @Property(tries = 100)
    void bookUpdateInvariantConditions(
            @ForAll("existingBook") Book existingBook,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String newTitle,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String newAuthor,
            @ForAll("optionalIsbn") String newIsbn,
            @ForAll("optionalPublisher") String newPublisher,
            @ForAll("optionalPublishYear") Integer newPublishYear) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 既存の蔵書の作成日時を記録
        LocalDateTime originalCreatedAt = existingBook.getCreatedAt();
        LocalDateTime originalUpdatedAt = existingBook.getUpdatedAt();
        
        // 更新前の時刻を記録
        LocalDateTime beforeUpdate = LocalDateTime.now();
        
        // 更新する蔵書情報を作成
        Book updatedBook = new Book();
        updatedBook.setId(existingBook.getId());
        updatedBook.setTitle(newTitle);
        updatedBook.setAuthor(newAuthor);
        updatedBook.setIsbn(newIsbn);
        updatedBook.setPublisher(newPublisher);
        updatedBook.setPublishYear(newPublishYear);
        
        // モックを設定
        when(bookMapper.selectById(existingBook.getId())).thenReturn(existingBook);
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // Act: 蔵書更新処理を実行
        Book result = bookService.updateBook(updatedBook);
        
        // 更新後の時刻を記録
        LocalDateTime afterUpdate = LocalDateTime.now();
        
        // Assert: 不変条件を検証
        
        // Requirement 5.1: 変更が保存される
        Assertions.assertThat(result.getTitle())
            .withFailMessage("タイトルが更新されていません。期待: %s, 実際: %s", 
                newTitle, result.getTitle())
            .isEqualTo(newTitle);
        
        Assertions.assertThat(result.getAuthor())
            .withFailMessage("著者が更新されていません。期待: %s, 実際: %s", 
                newAuthor, result.getAuthor())
            .isEqualTo(newAuthor);
        
        Assertions.assertThat(result.getIsbn())
            .withFailMessage("ISBNが更新されていません。期待: %s, 実際: %s", 
                newIsbn, result.getIsbn())
            .isEqualTo(newIsbn);
        
        Assertions.assertThat(result.getPublisher())
            .withFailMessage("出版社が更新されていません。期待: %s, 実際: %s", 
                newPublisher, result.getPublisher())
            .isEqualTo(newPublisher);
        
        Assertions.assertThat(result.getPublishYear())
            .withFailMessage("出版年が更新されていません。期待: %s, 実際: %s", 
                newPublishYear, result.getPublishYear())
            .isEqualTo(newPublishYear);
        
        // Requirement 5.4: updatedAtが更新される
        Assertions.assertThat(result.getUpdatedAt())
            .withFailMessage("updatedAtが設定されていません")
            .isNotNull();
        
        Assertions.assertThat(result.getUpdatedAt())
            .withFailMessage("updatedAtが更新前の値より後でなければなりません。" +
                "更新前: %s, 更新後: %s", originalUpdatedAt, result.getUpdatedAt())
            .isAfter(originalUpdatedAt);
        
        // updatedAtが更新処理の時刻範囲内にあることを確認
        Assertions.assertThat(result.getUpdatedAt())
            .withFailMessage("updatedAtが更新処理の時刻範囲内にありません。" +
                "範囲: %s - %s, 実際: %s", beforeUpdate, afterUpdate, result.getUpdatedAt())
            .isBetween(beforeUpdate.minusSeconds(1), afterUpdate.plusSeconds(1));
        
        // 不変条件: IDは変更されない
        Assertions.assertThat(result.getId())
            .withFailMessage("蔵書IDが変更されてはいけません")
            .isEqualTo(existingBook.getId());
        
        // 不変条件: createdAtは変更されない
        Assertions.assertThat(result.getCreatedAt())
            .withFailMessage("createdAtが変更されてはいけません。" +
                "元の値: %s, 更新後: %s", originalCreatedAt, result.getCreatedAt())
            .isEqualTo(originalCreatedAt);
        
        // 不変条件: 状態は維持される（貸出中の場合は特に重要）
        Assertions.assertThat(result.getStatus())
            .withFailMessage("蔵書の状態が変更されてはいけません。" +
                "元の状態: %s, 更新後: %s", existingBook.getStatus(), result.getStatus())
            .isEqualTo(existingBook.getStatus());
    }

    /**
     * 既存の蔵書を生成するプロバイダー
     */
    @Provide
    Arbitrary<Book> existingBook() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // title
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),  // author
            Arbitraries.strings().numeric().ofMinLength(10).ofMaxLength(13).optional(),  // isbn
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50).optional(),  // publisher
            Arbitraries.integers().between(1900, 2100).optional(),  // publishYear
            Arbitraries.of(BookStatus.AVAILABLE, BookStatus.LOANED, BookStatus.DECOMMISSIONED)  // status
        ).as((title, author, isbn, publisher, publishYear, status) -> {
            Book book = new Book();
            book.setId(UUID.randomUUID());
            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbn.orElse(null));
            book.setPublisher(publisher.orElse(null));
            book.setPublishYear(publishYear.orElse(null));
            book.setStatus(status);
            
            // 過去の日時を設定（更新日時が変更されたことを確認できるように）
            LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
            book.setCreatedAt(pastTime);
            book.setUpdatedAt(pastTime);
            
            return book;
        });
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
     * Feature: library-book-management, Property 11: 更新時の必須項目バリデーション
     * 
     * 任意のタイトルまたは著者を空にする更新に対して、更新処理は拒否される
     * 
     * Validates: Requirements 5.2
     */
    @Property(tries = 100)
    void updateWithEmptyRequiredFieldsIsRejected(
            @ForAll("existingBook") Book existingBook,
            @ForAll("emptyOrBlankString") String emptyValue,
            @ForAll boolean emptyTitle) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 更新する蔵書情報を作成
        Book updatedBook = new Book();
        updatedBook.setId(existingBook.getId());
        
        // タイトルまたは著者を空にする
        if (emptyTitle) {
            // タイトルを空にする
            updatedBook.setTitle(emptyValue);
            updatedBook.setAuthor("Valid Author");
        } else {
            // 著者を空にする
            updatedBook.setTitle("Valid Title");
            updatedBook.setAuthor(emptyValue);
        }
        
        updatedBook.setIsbn(existingBook.getIsbn());
        updatedBook.setPublisher(existingBook.getPublisher());
        updatedBook.setPublishYear(existingBook.getPublishYear());
        
        // モックを設定
        when(bookMapper.selectById(existingBook.getId())).thenReturn(existingBook);
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // Act & Assert: 更新処理が拒否されることを検証
        try {
            bookService.updateBook(updatedBook);
            
            // 例外が投げられなかった場合はテスト失敗
            Assertions.fail("必須項目が空の場合、更新処理は拒否されるべきです。" +
                "空にした項目: " + (emptyTitle ? "タイトル" : "著者") + 
                ", 値: '" + emptyValue + "'");
        } catch (IllegalArgumentException e) {
            // 期待される例外が投げられた
            String expectedMessage = emptyTitle ? "タイトルは必須です" : "著者は必須です";
            Assertions.assertThat(e.getMessage())
                .withFailMessage("エラーメッセージが期待と異なります。" +
                    "期待: '%s'を含む, 実際: '%s'", expectedMessage, e.getMessage())
                .contains(expectedMessage);
        }
    }

    /**
     * 空または空白文字列を生成するプロバイダー
     */
    @Provide
    Arbitrary<String> emptyOrBlankString() {
        return Arbitraries.oneOf(
            Arbitraries.just(null),
            Arbitraries.just(""),
            Arbitraries.just("   "),
            Arbitraries.just("\t"),
            Arbitraries.just("\n"),
            Arbitraries.just("  \t  \n  ")
        );
    }

    /**
     * Feature: library-book-management, Property 12: 貸出中蔵書の更新可能性
     * 
     * 任意の貸出中（status=LOANED）の蔵書に対して、
     * 情報更新後も状態はLOANEDのまま維持される
     * 
     * Validates: Requirements 5.3
     */
    @Property(tries = 100)
    void loanedBookCanBeUpdatedAndStatusRemains(
            @ForAll("loanedBook") Book loanedBook,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String newTitle,
            @ForAll @NotBlank @StringLength(min = 1, max = 255) String newAuthor,
            @ForAll("optionalIsbn") String newIsbn,
            @ForAll("optionalPublisher") String newPublisher,
            @ForAll("optionalPublishYear") Integer newPublishYear) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 更新前の状態を確認
        Assertions.assertThat(loanedBook.getStatus())
            .withFailMessage("テスト前提条件: 蔵書は貸出中でなければなりません")
            .isEqualTo(BookStatus.LOANED);
        
        // 更新する蔵書情報を作成
        Book updatedBook = new Book();
        updatedBook.setId(loanedBook.getId());
        updatedBook.setTitle(newTitle);
        updatedBook.setAuthor(newAuthor);
        updatedBook.setIsbn(newIsbn);
        updatedBook.setPublisher(newPublisher);
        updatedBook.setPublishYear(newPublishYear);
        
        // モックを設定
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // Act: 蔵書更新処理を実行
        Book result = bookService.updateBook(updatedBook);
        
        // Assert: Requirement 5.3 - 貸出中の状態が維持される
        Assertions.assertThat(result.getStatus())
            .withFailMessage("貸出中の蔵書を更新しても、状態はLOANEDのまま維持されるべきです。" +
                "更新前: %s, 更新後: %s", loanedBook.getStatus(), result.getStatus())
            .isEqualTo(BookStatus.LOANED);
        
        // 追加検証: 情報は正しく更新される
        Assertions.assertThat(result.getTitle())
            .withFailMessage("タイトルが更新されていません")
            .isEqualTo(newTitle);
        
        Assertions.assertThat(result.getAuthor())
            .withFailMessage("著者が更新されていません")
            .isEqualTo(newAuthor);
        
        Assertions.assertThat(result.getIsbn())
            .withFailMessage("ISBNが更新されていません")
            .isEqualTo(newIsbn);
        
        Assertions.assertThat(result.getPublisher())
            .withFailMessage("出版社が更新されていません")
            .isEqualTo(newPublisher);
        
        Assertions.assertThat(result.getPublishYear())
            .withFailMessage("出版年が更新されていません")
            .isEqualTo(newPublishYear);
        
        // 不変条件: IDは変更されない
        Assertions.assertThat(result.getId())
            .withFailMessage("蔵書IDが変更されてはいけません")
            .isEqualTo(loanedBook.getId());
        
        // 不変条件: createdAtは変更されない
        Assertions.assertThat(result.getCreatedAt())
            .withFailMessage("createdAtが変更されてはいけません")
            .isEqualTo(loanedBook.getCreatedAt());
        
        // updatedAtは更新される
        Assertions.assertThat(result.getUpdatedAt())
            .withFailMessage("updatedAtが更新されていません")
            .isNotNull()
            .isAfter(loanedBook.getUpdatedAt());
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
