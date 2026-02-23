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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 蔵書検索に関するプロパティベーステスト
 */
public class BookSearchPropertyTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private Validator validator;

    private BookService bookService;

    /**
     * Feature: library-book-management, Property 4: タイトル検索の部分一致
     * 
     * 任意の検索クエリに対して、タイトル検索の結果は全て検索クエリを部分文字列として含む
     * 
     * Validates: Requirements 2.1
     */
    @Property(tries = 100)
    void titleSearchPartialMatch(
            @ForAll @NotBlank @StringLength(min = 1, max = 20) String searchQuery,
            @ForAll("booksWithMatchingTitles") List<Book> booksWithMatchingTitles,
            @ForAll("booksWithNonMatchingTitles") List<Book> booksWithNonMatchingTitles) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 検索クエリを含むタイトルの蔵書のみを返すようにモックを設定
        List<Book> expectedResults = booksWithMatchingTitles.stream()
            .filter(book -> book.getTitle().toLowerCase().contains(searchQuery.toLowerCase()))
            .collect(Collectors.toList());
        
        when(bookMapper.selectByTitleLike(searchQuery.trim())).thenReturn(expectedResults);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: タイトル検索を実行
        List<Book> searchResults = bookService.findByTitle(searchQuery);
        
        // Assert: 部分一致の不変条件を検証
        
        // Requirement 2.1: 検索結果の全ての蔵書のタイトルが検索クエリを部分文字列として含む
        for (Book book : searchResults) {
            Assertions.assertThat(book.getTitle().toLowerCase())
                .withFailMessage("検索結果のタイトル '%s' は検索クエリ '%s' を含むべきです", 
                    book.getTitle(), searchQuery)
                .contains(searchQuery.toLowerCase());
        }
        
        // 検索結果の数が期待される数と一致することを確認
        Assertions.assertThat(searchResults.size())
            .withFailMessage("検索結果の数が期待される数と一致しません")
            .isEqualTo(expectedResults.size());
        
        // 検索結果の各蔵書が期待される結果に含まれることを確認
        for (Book book : searchResults) {
            boolean found = expectedResults.stream()
                .anyMatch(expected -> expected.getId().equals(book.getId()));
            Assertions.assertThat(found)
                .withFailMessage("検索結果に予期しない蔵書が含まれています: %s", book.getTitle())
                .isTrue();
        }
    }

    /**
     * Feature: library-book-management, Property 6: ISBN検索の完全性
     * 
     * 任意のISBNに対して、ISBN検索の結果は指定したISBNを持つ全ての蔵書を含む
     * 
     * Validates: Requirements 2.3
     */
    @Property(tries = 100)
    void isbnSearchCompleteness(
            @ForAll @NotBlank @StringLength(min = 10, max = 13) String isbn,
            @ForAll("booksWithMatchingIsbn") List<Book> booksWithMatchingIsbn,
            @ForAll("booksWithDifferentIsbn") List<Book> booksWithDifferentIsbn) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 指定したISBNを持つ蔵書のみを返すようにモックを設定
        List<Book> expectedResults = booksWithMatchingIsbn.stream()
            .filter(book -> book.getIsbn() != null && book.getIsbn().equals(isbn))
            .collect(Collectors.toList());
        
        when(bookMapper.selectByIsbn(isbn.trim())).thenReturn(expectedResults);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: ISBN検索を実行
        List<Book> searchResults = bookService.findByIsbn(isbn);
        
        // Assert: 完全性の不変条件を検証
        
        // Requirement 2.3: 指定したISBNを持つ全ての蔵書が検索結果に含まれる
        for (Book expectedBook : expectedResults) {
            boolean found = searchResults.stream()
                .anyMatch(result -> result.getId().equals(expectedBook.getId()));
            Assertions.assertThat(found)
                .withFailMessage("ISBN '%s' の蔵書 '%s' が検索結果に含まれていません", 
                    isbn, expectedBook.getTitle())
                .isTrue();
        }
        
        // 検索結果の数が期待される数と一致することを確認
        Assertions.assertThat(searchResults.size())
            .withFailMessage("検索結果の数が期待される数と一致しません。期待: %d, 実際: %d", 
                expectedResults.size(), searchResults.size())
            .isEqualTo(expectedResults.size());
        
        // 検索結果の各蔵書が期待される結果に含まれることを確認
        for (Book book : searchResults) {
            boolean found = expectedResults.stream()
                .anyMatch(expected -> expected.getId().equals(book.getId()));
            Assertions.assertThat(found)
                .withFailMessage("検索結果に予期しない蔵書が含まれています: %s (ISBN: %s)", 
                    book.getTitle(), book.getIsbn())
                .isTrue();
        }
        
        // 検索結果の全ての蔵書が指定したISBNを持つことを確認
        for (Book book : searchResults) {
            Assertions.assertThat(book.getIsbn())
                .withFailMessage("検索結果の蔵書 '%s' のISBN '%s' は検索クエリ '%s' と一致すべきです", 
                    book.getTitle(), book.getIsbn(), isbn)
                .isEqualTo(isbn);
        }
    }

    /**
     * Feature: library-book-management, Property 5: 著者検索の完全性
     * 
     * 任意の著者名に対して、著者検索の結果は指定した著者名を持つ全ての蔵書を含む
     * 
     * Validates: Requirements 2.2
     */
    @Property(tries = 100)
    void authorSearchCompleteness(
            @ForAll @NotBlank @StringLength(min = 1, max = 20) String authorName,
            @ForAll("booksWithMatchingAuthor") List<Book> booksWithMatchingAuthor,
            @ForAll("booksWithDifferentAuthor") List<Book> booksWithDifferentAuthor) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 指定した著者名を持つ蔵書のみを返すようにモックを設定
        List<Book> expectedResults = booksWithMatchingAuthor.stream()
            .filter(book -> book.getAuthor().toLowerCase().contains(authorName.toLowerCase()))
            .collect(Collectors.toList());
        
        when(bookMapper.selectByAuthorLike(authorName.trim())).thenReturn(expectedResults);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: 著者検索を実行
        List<Book> searchResults = bookService.findByAuthor(authorName);
        
        // Assert: 完全性の不変条件を検証
        
        // Requirement 2.2: 指定した著者名を持つ全ての蔵書が検索結果に含まれる
        for (Book expectedBook : expectedResults) {
            boolean found = searchResults.stream()
                .anyMatch(result -> result.getId().equals(expectedBook.getId()));
            Assertions.assertThat(found)
                .withFailMessage("著者 '%s' の蔵書 '%s' が検索結果に含まれていません", 
                    authorName, expectedBook.getTitle())
                .isTrue();
        }
        
        // 検索結果の数が期待される数と一致することを確認
        Assertions.assertThat(searchResults.size())
            .withFailMessage("検索結果の数が期待される数と一致しません。期待: %d, 実際: %d", 
                expectedResults.size(), searchResults.size())
            .isEqualTo(expectedResults.size());
        
        // 検索結果の各蔵書が期待される結果に含まれることを確認
        for (Book book : searchResults) {
            boolean found = expectedResults.stream()
                .anyMatch(expected -> expected.getId().equals(book.getId()));
            Assertions.assertThat(found)
                .withFailMessage("検索結果に予期しない蔵書が含まれています: %s (著者: %s)", 
                    book.getTitle(), book.getAuthor())
                .isTrue();
        }
        
        // 検索結果の全ての蔵書が指定した著者名を含むことを確認
        for (Book book : searchResults) {
            Assertions.assertThat(book.getAuthor().toLowerCase())
                .withFailMessage("検索結果の著者 '%s' は検索クエリ '%s' を含むべきです", 
                    book.getAuthor(), authorName)
                .contains(authorName.toLowerCase());
        }
    }

    /**
     * 検索クエリを含むタイトルの蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithMatchingTitles() {
        return Arbitraries.strings()
            .withCharRange('a', 'z')
            .ofMinLength(3)
            .ofMaxLength(15)
            .flatMap(query -> 
                Arbitraries.of(
                    // クエリがタイトルの先頭にある
                    query + " Additional Text",
                    // クエリがタイトルの中間にある
                    "Prefix " + query + " Suffix",
                    // クエリがタイトルの末尾にある
                    "Some Title " + query,
                    // クエリがタイトル全体
                    query,
                    // 大文字小文字が混在
                    query.toUpperCase() + " Book",
                    "The " + capitalizeFirst(query) + " Story"
                ).list().ofMinSize(1).ofMaxSize(3)
                .map(titles -> titles.stream()
                    .map(title -> createTestBook(title, "Test Author", null))
                    .collect(Collectors.toList()))
            );
    }

    /**
     * 検索クエリを含まないタイトルの蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithNonMatchingTitles() {
        return Arbitraries.of(
            "Different Book",
            "Another Title",
            "Unrelated Story",
            "Something Else",
            "Other Content",
            "Random Text"
        ).list().ofMinSize(0).ofMaxSize(2)
        .map(titles -> titles.stream()
            .map(title -> createTestBook(title, "Test Author", null))
            .collect(Collectors.toList()));
    }

    /**
     * 検索クエリを含む著者名の蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithMatchingAuthor() {
        return Arbitraries.strings()
            .withCharRange('a', 'z')
            .ofMinLength(3)
            .ofMaxLength(15)
            .flatMap(authorQuery -> 
                Arbitraries.of(
                    // クエリが著者名の先頭にある
                    authorQuery + " Smith",
                    // クエリが著者名の中間にある
                    "John " + authorQuery + " Jr",
                    // クエリが著者名の末尾にある
                    "Dr " + authorQuery,
                    // クエリが著者名全体
                    authorQuery,
                    // 大文字小文字が混在
                    authorQuery.toUpperCase() + " Author",
                    capitalizeFirst(authorQuery) + " Writer"
                ).list().ofMinSize(1).ofMaxSize(3)
                .map(authors -> authors.stream()
                    .map(author -> createTestBook("Test Book " + UUID.randomUUID().toString().substring(0, 8), author, null))
                    .collect(Collectors.toList()))
            );
    }

    /**
     * 検索クエリを含まない著者名の蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithDifferentAuthor() {
        return Arbitraries.of(
            "Different Author",
            "Another Writer",
            "Unrelated Person",
            "Someone Else",
            "Other Writer",
            "Random Author"
        ).list().ofMinSize(0).ofMaxSize(2)
        .map(authors -> authors.stream()
            .map(author -> createTestBook("Test Book " + UUID.randomUUID().toString().substring(0, 8), author, null))
            .collect(Collectors.toList()));
    }

    /**
     * 指定したISBNを持つ蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithMatchingIsbn() {
        return Arbitraries.strings()
            .numeric()
            .ofMinLength(10)
            .ofMaxLength(13)
            .flatMap(isbn -> 
                Arbitraries.integers().between(1, 5)
                .map(count -> {
                    List<Book> books = new ArrayList<>();
                    for (int i = 0; i < count; i++) {
                        books.add(createTestBook(
                            "Book Title " + (i + 1) + " " + UUID.randomUUID().toString().substring(0, 8),
                            "Author " + (i + 1),
                            isbn
                        ));
                    }
                    return books;
                })
            );
    }

    /**
     * 異なるISBNを持つ蔵書リストを生成するプロバイダー
     */
    @Provide
    Arbitrary<List<Book>> booksWithDifferentIsbn() {
        return Arbitraries.strings()
            .numeric()
            .ofMinLength(10)
            .ofMaxLength(13)
            .list().ofMinSize(0).ofMaxSize(2)
            .map(isbns -> isbns.stream()
                .map(isbn -> createTestBook(
                    "Different Book " + UUID.randomUUID().toString().substring(0, 8),
                    "Different Author",
                    isbn
                ))
                .collect(Collectors.toList()));
    }

    /**
     * テスト用の蔵書を作成するヘルパーメソッド
     */
    private Book createTestBook(String title, String author, String isbn) {
        Book book = new Book();
        book.setId(UUID.randomUUID());
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublisher("Test Publisher");
        book.setPublishYear(2023);
        book.setStatus(BookStatus.AVAILABLE);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        return book;
    }

    /**
     * Feature: library-book-management, Property 7: ID検索の一意性
     * 
     * 任意の存在する蔵書IDに対して、ID検索は該当する蔵書を正確に返す
     * 
     * Validates: Requirements 2.4
     */
    @Property(tries = 100)
    void idSearchUniqueness(@ForAll("existingBook") Book existingBook) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 指定したIDの蔵書を返すようにモックを設定
        when(bookMapper.selectById(existingBook.getId())).thenReturn(existingBook);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: ID検索を実行
        Book searchResult = bookService.findById(existingBook.getId());
        
        // Assert: 一意性の不変条件を検証
        
        // Requirement 2.4: ID検索は該当する蔵書を正確に返す
        Assertions.assertThat(searchResult)
            .withFailMessage("ID '%s' の蔵書が見つかりませんでした", existingBook.getId())
            .isNotNull();
        
        // 検索結果のIDが検索クエリと一致することを確認
        Assertions.assertThat(searchResult.getId())
            .withFailMessage("検索結果のID '%s' は検索クエリ '%s' と一致すべきです", 
                searchResult.getId(), existingBook.getId())
            .isEqualTo(existingBook.getId());
        
        // 検索結果が期待される蔵書と同じであることを確認
        Assertions.assertThat(searchResult.getTitle())
            .withFailMessage("検索結果のタイトルが期待される値と一致しません")
            .isEqualTo(existingBook.getTitle());
        
        Assertions.assertThat(searchResult.getAuthor())
            .withFailMessage("検索結果の著者が期待される値と一致しません")
            .isEqualTo(existingBook.getAuthor());
        
        Assertions.assertThat(searchResult.getIsbn())
            .withFailMessage("検索結果のISBNが期待される値と一致しません")
            .isEqualTo(existingBook.getIsbn());
        
        Assertions.assertThat(searchResult.getStatus())
            .withFailMessage("検索結果の状態が期待される値と一致しません")
            .isEqualTo(existingBook.getStatus());
    }

    /**
     * 存在する蔵書を生成するプロバイダー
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
            book.setCreatedAt(LocalDateTime.now());
            book.setUpdatedAt(LocalDateTime.now());
            return book;
        });
    }

    /**
     * Feature: library-book-management, Property 8: 検索結果のソート
     * 
     * 任意の複数の蔵書を返す検索に対して、結果はタイトルの昇順でソートされている
     * 
     * Validates: Requirements 2.5
     */
    @Property(tries = 100)
    void searchResultsSorting(@ForAll("multipleBooks") List<Book> books) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 蔵書リストをタイトルの昇順でソート（期待される結果）
        List<Book> sortedBooks = new ArrayList<>(books);
        sortedBooks.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
        
        // 検索メソッドがソート済みのリストを返すようにモックを設定
        when(bookMapper.selectByTitleLike(anyString())).thenReturn(sortedBooks);
        when(bookMapper.selectByAuthorLike(anyString())).thenReturn(sortedBooks);
        when(bookMapper.selectByStatusNot(BookStatus.DECOMMISSIONED)).thenReturn(sortedBooks);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act & Assert: 各検索メソッドでソートを検証
        
        // タイトル検索のソート検証
        List<Book> titleSearchResults = bookService.findByTitle("test");
        verifySortedByTitle(titleSearchResults, "タイトル検索");
        
        // 著者検索のソート検証
        List<Book> authorSearchResults = bookService.findByAuthor("test");
        verifySortedByTitle(authorSearchResults, "著者検索");
        
        // 全件検索のソート検証
        List<Book> allResults = bookService.findAll();
        verifySortedByTitle(allResults, "全件検索");
    }

    /**
     * タイトルの昇順でソートされていることを検証するヘルパーメソッド
     */
    private void verifySortedByTitle(List<Book> books, String searchType) {
        // Requirement 2.5: 検索結果はタイトルの昇順でソートされている
        for (int i = 0; i < books.size() - 1; i++) {
            String currentTitle = books.get(i).getTitle();
            String nextTitle = books.get(i + 1).getTitle();
            
            int comparison = currentTitle.compareToIgnoreCase(nextTitle);
            
            Assertions.assertThat(comparison)
                .withFailMessage(
                    "%sの結果がタイトルの昇順でソートされていません。" +
                    "位置 %d のタイトル '%s' は位置 %d のタイトル '%s' より後に来るべきです",
                    searchType, i, currentTitle, i + 1, nextTitle
                )
                .isLessThanOrEqualTo(0);
        }
    }

    /**
     * 複数の蔵書リストを生成するプロバイダー（ソートテスト用）
     */
    @Provide
    Arbitrary<List<Book>> multipleBooks() {
        return Arbitraries.integers().between(2, 10)
            .flatMap(count -> {
                // 各蔵書のArbitraryを作成
                Arbitrary<Book> bookArbitrary = Combinators.combine(
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30),  // title
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30)   // author
                ).as((title, author) -> createTestBook(title, author, null));
                
                // 指定された数の蔵書リストを生成
                return bookArbitrary.list().ofSize(count);
            });
    }

    /**
     * 文字列の最初の文字を大文字にするヘルパーメソッド
     */
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * Feature: library-book-management, Property 15: 除籍蔵書の検索除外
     * 
     * 任意の検索クエリに対して、通常の検索結果には除籍（status=DECOMMISSIONED）の蔵書は含まれない
     * 
     * Validates: Requirements 6.4
     */
    @Property(tries = 100)
    void decommissionedBooksExcludedFromSearch(
            @ForAll @NotBlank @StringLength(min = 1, max = 20) String searchQuery,
            @ForAll("mixedStatusBooks") List<Book> mixedStatusBooks) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 検索クエリに一致する蔵書のうち、除籍されていないもののみを期待結果とする
        List<Book> nonDecommissionedBooks = mixedStatusBooks.stream()
            .filter(book -> book.getStatus() != BookStatus.DECOMMISSIONED)
            .filter(book -> book.getTitle().toLowerCase().contains(searchQuery.toLowerCase()))
            .collect(Collectors.toList());
        
        // 全件検索用（除籍を除く）
        List<Book> allNonDecommissioned = mixedStatusBooks.stream()
            .filter(book -> book.getStatus() != BookStatus.DECOMMISSIONED)
            .collect(Collectors.toList());
        
        // モックを設定
        when(bookMapper.selectByTitleLike(searchQuery.trim())).thenReturn(nonDecommissionedBooks);
        when(bookMapper.selectByStatusNot(BookStatus.DECOMMISSIONED)).thenReturn(allNonDecommissioned);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: 検索を実行
        List<Book> titleSearchResults = bookService.findByTitle(searchQuery);
        List<Book> allResults = bookService.findAll();
        
        // Assert: 除籍蔵書の検索除外を検証
        
        // Requirement 6.4: タイトル検索結果に除籍蔵書が含まれない
        for (Book book : titleSearchResults) {
            Assertions.assertThat(book.getStatus())
                .withFailMessage(
                    "タイトル検索結果に除籍蔵書が含まれています。蔵書: '%s' (ID: %s, 状態: %s)",
                    book.getTitle(), book.getId(), book.getStatus()
                )
                .isNotEqualTo(BookStatus.DECOMMISSIONED);
        }
        
        // Requirement 6.4: 全件検索結果に除籍蔵書が含まれない
        for (Book book : allResults) {
            Assertions.assertThat(book.getStatus())
                .withFailMessage(
                    "全件検索結果に除籍蔵書が含まれています。蔵書: '%s' (ID: %s, 状態: %s)",
                    book.getTitle(), book.getId(), book.getStatus()
                )
                .isNotEqualTo(BookStatus.DECOMMISSIONED);
        }
        
        // 検索結果の数が期待される数と一致することを確認
        Assertions.assertThat(titleSearchResults.size())
            .withFailMessage(
                "タイトル検索結果の数が期待される数と一致しません。期待: %d, 実際: %d",
                nonDecommissionedBooks.size(), titleSearchResults.size()
            )
            .isEqualTo(nonDecommissionedBooks.size());
        
        Assertions.assertThat(allResults.size())
            .withFailMessage(
                "全件検索結果の数が期待される数と一致しません。期待: %d, 実際: %d",
                allNonDecommissioned.size(), allResults.size()
            )
            .isEqualTo(allNonDecommissioned.size());
        
        // 除籍蔵書が元のリストに含まれていた場合、それらが検索結果に含まれないことを確認
        List<Book> decommissionedBooks = mixedStatusBooks.stream()
            .filter(book -> book.getStatus() == BookStatus.DECOMMISSIONED)
            .collect(Collectors.toList());
        
        for (Book decommissionedBook : decommissionedBooks) {
            boolean foundInTitleSearch = titleSearchResults.stream()
                .anyMatch(result -> result.getId().equals(decommissionedBook.getId()));
            
            Assertions.assertThat(foundInTitleSearch)
                .withFailMessage(
                    "除籍蔵書 '%s' (ID: %s) がタイトル検索結果に含まれています",
                    decommissionedBook.getTitle(), decommissionedBook.getId()
                )
                .isFalse();
            
            boolean foundInAllSearch = allResults.stream()
                .anyMatch(result -> result.getId().equals(decommissionedBook.getId()));
            
            Assertions.assertThat(foundInAllSearch)
                .withFailMessage(
                    "除籍蔵書 '%s' (ID: %s) が全件検索結果に含まれています",
                    decommissionedBook.getTitle(), decommissionedBook.getId()
                )
                .isFalse();
        }
    }

    /**
     * 様々な状態の蔵書リストを生成するプロバイダー（除籍を含む）
     */
    @Provide
    Arbitrary<List<Book>> mixedStatusBooks() {
        return Arbitraries.integers().between(3, 10)
            .flatMap(count -> {
                // 各蔵書のArbitraryを作成（様々な状態を含む）
                Arbitrary<Book> bookArbitrary = Combinators.combine(
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30),  // title
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30),  // author
                    Arbitraries.of(BookStatus.AVAILABLE, BookStatus.LOANED, BookStatus.DECOMMISSIONED)  // status
                ).as((title, author, status) -> {
                    Book book = createTestBook(title, author, null);
                    book.setStatus(status);
                    
                    // 除籍蔵書の場合は除籍情報を設定
                    if (status == BookStatus.DECOMMISSIONED) {
                        book.setDecommissionedAt(LocalDateTime.now().minusDays(1));
                        book.setDecommissionReason("テスト用除籍");
                    }
                    
                    return book;
                });
                
                // 指定された数の蔵書リストを生成
                return bookArbitrary.list().ofSize(count);
            });
    }

    /**
     * Feature: library-book-management, Property 9: 在庫集計の正確性
     * 
     * 任意の同一ISBNを持つ蔵書群に対して、集計結果の総冊数は該当する蔵書の数と等しく、
     * 利用可能冊数+貸出中冊数+除籍冊数=総冊数が成り立つ
     * 
     * Validates: Requirements 2.6, 2.7
     */
    @Property(tries = 100)
    void inventoryAggregationAccuracy(
            @ForAll @NotBlank @StringLength(min = 10, max = 13) String isbn,
            @ForAll("booksWithSameIsbn") List<Book> booksWithSameIsbn) {
        
        // Arrange: モックを初期化
        MockitoAnnotations.openMocks(this);
        bookService = new BookService(bookMapper, validator);
        
        // 同じISBNを持つ蔵書を設定
        List<Book> booksForIsbn = new ArrayList<>();
        for (Book book : booksWithSameIsbn) {
            Book bookCopy = createTestBook(book.getTitle(), book.getAuthor(), isbn);
            bookCopy.setStatus(book.getStatus());
            booksForIsbn.add(bookCopy);
        }
        
        // 各状態の蔵書数を計算
        long expectedTotalCount = booksForIsbn.size();
        long expectedAvailableCount = booksForIsbn.stream()
            .filter(b -> b.getStatus() == BookStatus.AVAILABLE)
            .count();
        long expectedLoanedCount = booksForIsbn.stream()
            .filter(b -> b.getStatus() == BookStatus.LOANED)
            .count();
        long expectedDecommissionedCount = booksForIsbn.stream()
            .filter(b -> b.getStatus() == BookStatus.DECOMMISSIONED)
            .count();
        
        // 在庫集計結果を作成
        Map<String, Object> inventorySummary = new HashMap<>();
        inventorySummary.put("total_count", expectedTotalCount);
        inventorySummary.put("available_count", expectedAvailableCount);
        inventorySummary.put("loaned_count", expectedLoanedCount);
        inventorySummary.put("decommissioned_count", expectedDecommissionedCount);
        
        // モックを設定
        when(bookMapper.selectInventorySummaryByIsbn(isbn.trim())).thenReturn(inventorySummary);
        when(validator.validate(org.mockito.ArgumentMatchers.any())).thenReturn(Collections.emptySet());
        
        // Act: 在庫集計を取得
        Map<String, Object> result = bookService.getInventorySummary(isbn);
        
        // Assert: 在庫集計の正確性を検証
        
        // Requirement 2.6: 集計結果の総冊数は該当する蔵書の数と等しい
        Long actualTotalCount = ((Number) result.get("total_count")).longValue();
        Assertions.assertThat(actualTotalCount)
            .withFailMessage("総冊数が期待される値と一致しません。期待: %d, 実際: %d", 
                expectedTotalCount, actualTotalCount)
            .isEqualTo(expectedTotalCount);
        
        // Requirement 2.7: 利用可能冊数+貸出中冊数+除籍冊数=総冊数が成り立つ
        Long actualAvailableCount = ((Number) result.get("available_count")).longValue();
        Long actualLoanedCount = ((Number) result.get("loaned_count")).longValue();
        Long actualDecommissionedCount = ((Number) result.get("decommissioned_count")).longValue();
        
        long sumOfStatusCounts = actualAvailableCount + actualLoanedCount + actualDecommissionedCount;
        
        Assertions.assertThat(sumOfStatusCounts)
            .withFailMessage(
                "利用可能冊数(%d) + 貸出中冊数(%d) + 除籍冊数(%d) = %d は総冊数(%d)と等しくなければなりません",
                actualAvailableCount, actualLoanedCount, actualDecommissionedCount, 
                sumOfStatusCounts, actualTotalCount
            )
            .isEqualTo(actualTotalCount);
        
        // 各状態の冊数が期待される値と一致することを確認
        Assertions.assertThat(actualAvailableCount)
            .withFailMessage("利用可能冊数が期待される値と一致しません。期待: %d, 実際: %d", 
                expectedAvailableCount, actualAvailableCount)
            .isEqualTo(expectedAvailableCount);
        
        Assertions.assertThat(actualLoanedCount)
            .withFailMessage("貸出中冊数が期待される値と一致しません。期待: %d, 実際: %d", 
                expectedLoanedCount, actualLoanedCount)
            .isEqualTo(expectedLoanedCount);
        
        Assertions.assertThat(actualDecommissionedCount)
            .withFailMessage("除籍冊数が期待される値と一致しません。期待: %d, 実際: %d", 
                expectedDecommissionedCount, actualDecommissionedCount)
            .isEqualTo(expectedDecommissionedCount);
    }

    /**
     * 同じISBNを持つ蔵書リストを生成するプロバイダー（様々な状態を含む）
     */
    @Provide
    Arbitrary<List<Book>> booksWithSameIsbn() {
        return Arbitraries.integers().between(1, 10)
            .flatMap(count -> {
                // 各蔵書のArbitraryを作成（様々な状態を含む）
                Arbitrary<Book> bookArbitrary = Combinators.combine(
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30),  // title
                    Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(30),  // author
                    Arbitraries.of(BookStatus.AVAILABLE, BookStatus.LOANED, BookStatus.DECOMMISSIONED)  // status
                ).as((title, author, status) -> {
                    Book book = createTestBook(title, author, null);
                    book.setStatus(status);
                    return book;
                });
                
                // 指定された数の蔵書リストを生成
                return bookArbitrary.list().ofSize(count);
            });
    }
}