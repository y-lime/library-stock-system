package com.library.management.mapper;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * BookMapperのユニットテスト
 */
@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:application-test.properties")
class BookMapperTest {

    @Autowired
    private BookMapper bookMapper;

    private Book testBook1;
    private Book testBook2;
    private Book testBook3;

    @BeforeEach
    void setUp() {
        // テストデータの準備
        testBook1 = createTestBook("978-4-12-345678-9", "Javaプログラミング入門", "田中太郎", "技術出版社", 2023);
        testBook2 = createTestBook("978-4-98-765432-1", "Spring Boot実践ガイド", "佐藤花子", "開発出版", 2022);
        testBook3 = createTestBook("978-4-12-345678-9", "Javaプログラミング応用", "田中太郎", "技術出版社", 2024); // 同じISBN
    }

    private Book createTestBook(String isbn, String title, String author, String publisher, Integer publishYear) {
        Book book = new Book();
        book.setId(UUID.randomUUID());
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishYear(publishYear);
        book.setStatus(BookStatus.AVAILABLE);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        return book;
    }

    @Test
    void testInsertAndSelectById() {
        // Given
        Book book = testBook1;

        // When
        bookMapper.insert(book);
        Book retrieved = bookMapper.selectById(book.getId());

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getId()).isEqualTo(book.getId());
        assertThat(retrieved.getTitle()).isEqualTo(book.getTitle());
        assertThat(retrieved.getAuthor()).isEqualTo(book.getAuthor());
        assertThat(retrieved.getIsbn()).isEqualTo(book.getIsbn());
        assertThat(retrieved.getStatus()).isEqualTo(BookStatus.AVAILABLE);
    }

    @Test
    void testSelectByIdNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        // When
        Book retrieved = bookMapper.selectById(nonExistentId);

        // Then
        assertThat(retrieved).isNull();
    }

    @Test
    void testSelectAll() {
        // Given
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);

        // When
        List<Book> books = bookMapper.selectAll();

        // Then
        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Javaプログラミング入門", "Spring Boot実践ガイド");
    }

    @Test
    void testUpdate() {
        // Given
        bookMapper.insert(testBook1);
        testBook1.setTitle("更新されたタイトル");
        testBook1.setStatus(BookStatus.LOANED);
        testBook1.setUpdatedAt(LocalDateTime.now());

        // When
        bookMapper.update(testBook1);
        Book updated = bookMapper.selectById(testBook1.getId());

        // Then
        assertThat(updated.getTitle()).isEqualTo("更新されたタイトル");
        assertThat(updated.getStatus()).isEqualTo(BookStatus.LOANED);
    }

    @Test
    void testDelete() {
        // Given
        bookMapper.insert(testBook1);

        // When
        bookMapper.delete(testBook1.getId());
        Book deleted = bookMapper.selectById(testBook1.getId());

        // Then
        assertThat(deleted).isNull();
    }

    @Test
    void testSelectByIsbn() {
        // Given
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook3); // 同じISBN

        // When
        List<Book> books = bookMapper.selectByIsbn("978-4-12-345678-9");

        // Then
        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Javaプログラミング入門", "Javaプログラミング応用");
    }

    @Test
    void testSelectByTitleLike() {
        // Given
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        List<Book> books = bookMapper.selectByTitleLike("Java");

        // Then
        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Javaプログラミング入門", "Javaプログラミング応用");
    }

    @Test
    void testSelectByAuthorLike() {
        // Given
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        List<Book> books = bookMapper.selectByAuthorLike("田中");

        // Then
        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getAuthor)
                .containsOnly("田中太郎");
    }

    @Test
    void testSelectByStatus() {
        // Given
        testBook1.setStatus(BookStatus.AVAILABLE);
        testBook2.setStatus(BookStatus.LOANED);
        testBook3.setStatus(BookStatus.AVAILABLE);
        
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        List<Book> availableBooks = bookMapper.selectByStatus(BookStatus.AVAILABLE);
        List<Book> loanedBooks = bookMapper.selectByStatus(BookStatus.LOANED);

        // Then
        assertThat(availableBooks).hasSize(2);
        assertThat(loanedBooks).hasSize(1);
        assertThat(loanedBooks.get(0).getTitle()).isEqualTo("Spring Boot実践ガイド");
    }

    @Test
    void testSelectByStatusNot() {
        // Given
        testBook1.setStatus(BookStatus.AVAILABLE);
        testBook2.setStatus(BookStatus.LOANED);
        testBook3.setStatus(BookStatus.DECOMMISSIONED);
        
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        List<Book> notDecommissioned = bookMapper.selectByStatusNot(BookStatus.DECOMMISSIONED);

        // Then
        assertThat(notDecommissioned).hasSize(2);
        assertThat(notDecommissioned).extracting(Book::getStatus)
                .containsExactlyInAnyOrder(BookStatus.AVAILABLE, BookStatus.LOANED);
    }

    @Test
    void testSelectInventorySummaryByIsbn() {
        // Given
        testBook1.setStatus(BookStatus.AVAILABLE);
        testBook2.setStatus(BookStatus.LOANED);
        testBook3.setStatus(BookStatus.AVAILABLE); // 同じISBN
        
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        Map<String, Object> summary = bookMapper.selectInventorySummaryByIsbn("978-4-12-345678-9");

        // Then
        assertThat(summary).isNotNull();
        assertThat(summary.get("TOTAL_COUNT")).isEqualTo(2L);
        assertThat(summary.get("AVAILABLE_COUNT")).isEqualTo(2L);
        assertThat(summary.get("LOANED_COUNT")).isEqualTo(0L);
        assertThat(summary.get("DECOMMISSIONED_COUNT")).isEqualTo(0L);
    }

    @Test
    void testCountByStatus() {
        // Given
        testBook1.setStatus(BookStatus.AVAILABLE);
        testBook2.setStatus(BookStatus.LOANED);
        testBook3.setStatus(BookStatus.AVAILABLE);
        
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);
        bookMapper.insert(testBook3);

        // When
        long availableCount = bookMapper.countByStatus(BookStatus.AVAILABLE);
        long loanedCount = bookMapper.countByStatus(BookStatus.LOANED);
        long decommissionedCount = bookMapper.countByStatus(BookStatus.DECOMMISSIONED);

        // Then
        assertThat(availableCount).isEqualTo(2);
        assertThat(loanedCount).isEqualTo(1);
        assertThat(decommissionedCount).isEqualTo(0);
    }

    @Test
    void testSearchWithEmptyResults() {
        // Given
        bookMapper.insert(testBook1);

        // When
        List<Book> books = bookMapper.selectByTitleLike("存在しないタイトル");

        // Then
        assertThat(books).isEmpty();
    }

    @Test
    void testCaseInsensitiveSearch() {
        // Given
        bookMapper.insert(testBook1);

        // When
        List<Book> books = bookMapper.selectByTitleLike("java"); // 小文字で検索

        // Then
        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Javaプログラミング入門");
    }
}