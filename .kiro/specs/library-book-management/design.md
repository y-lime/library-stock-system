# 設計書

## 概要

図書館蔵書管理システムは、図書館員が蔵書と利用者を効率的に管理するためのシステムです。本システムは、蔵書の登録・検索・更新・除籍、利用者の登録・検索・更新・無効化、貸出・返却処理、履歴管理、統計情報の提供、システム設定の管理を行います。

システムはSpring Bootベースの3層Webアプリケーションとして実装され、図書館員がブラウザを通じて操作できるようにします。画面はThymeleafテンプレートエンジンで構築し、データの永続化にはPostgreSQLデータベースを使用します。

## アーキテクチャ

システムはSpring Bootベースの3層Webアプリケーションアーキテクチャで設計します：

```
┌─────────────────────────────────────────────┐
│         プレゼンテーション層                 │
│    (View - Thymeleaf Templates)             │
│  - HTMLテンプレート                          │
│  - フォーム入力・バリデーション              │
│  - データ表示・テーブル・統計                │
│  - CSS/JavaScript                           │
└─────────────────────────────────────────────┘
                    ↓ HTTP Request/Response
┌─────────────────────────────────────────────┐
│         アプリケーション層                   │
│    (Controller + Service - Spring Boot)     │
│  - コントローラー（リクエスト処理）          │
│  - サービス層（ビジネスロジック）            │
│  - バリデーション                            │
│  - エラーハンドリング                        │
│  - トランザクション管理                      │
└─────────────────────────────────────────────┘
                    ↓ JPA/Hibernate
┌─────────────────────────────────────────────┐
│         データアクセス層                     │
│    (Repository - Spring Data JPA)           │
│  - エンティティ（ドメインモデル）            │
│  - リポジトリインターフェース                │
│  - データアクセスロジック                    │
└─────────────────────────────────────────────┘
                    ↓ JDBC
┌─────────────────────────────────────────────┐
│         データベース層                       │
│    (PostgreSQL)                             │
│  - テーブル                                  │
│  - インデックス                              │
│  - 制約                                      │
└─────────────────────────────────────────────┘
```

### 層の詳細

#### 1. プレゼンテーション層（View）
- **技術**: Thymeleaf + HTML + CSS + JavaScript
- **責任**: 
  - ユーザーインターフェースの提供
  - ユーザー入力の受付
  - データの表示
  - クライアント側バリデーション
- **主要テンプレート**:
  - 蔵書管理画面（一覧、登録、編集、詳細）
  - 利用者管理画面（一覧、登録、編集、詳細）
  - 貸出・返却画面
  - 貸出履歴画面
  - 統計ダッシュボード
  - システム設定画面

#### 2. アプリケーション層（Controller + Service）
- **技術**: Spring Boot + Spring MVC + Spring Service
- **責任**:
  - HTTPリクエストの処理
  - リクエストのバリデーション
  - ビジネスロジックの実行
  - トランザクション管理
  - エラーハンドリング
  - ビューへのデータ渡し
- **主要コンポーネント**:
  - BookController: 蔵書管理
  - PatronController: 利用者管理
  - LoanController: 貸出管理
  - StatisticsController: 統計情報
  - ConfigController: システム設定
  - BookService: 蔵書ビジネスロジック
  - PatronService: 利用者ビジネスロジック
  - LoanService: 貸出ビジネスロジック
  - StatisticsService: 統計計算
  - ConfigService: 設定管理

#### 3. データアクセス層（Mapper）
- **技術**: MyBatis
- **責任**:
  - データの永続化
  - データアクセスロジック
  - SQLマッピング
  - クエリ実行
- **主要コンポーネント**:
  - Book Model
  - Patron Model
  - Loan Model
  - SystemConfig Model
  - BookMapper
  - PatronMapper
  - LoanMapper
  - ConfigMapper

#### 4. データベース層
- **技術**: PostgreSQL
- **責任**:
  - データの永続化
  - データ整合性の保証
  - トランザクション管理
  - インデックスによる検索最適化

### 設計原則

1. **関心の分離**: 各層は明確な責任を持ち、他の層に依存しない
2. **依存性注入**: Spring DIコンテナによる依存性管理
3. **単一責任の原則**: 各クラスは一つの責任のみを持つ
4. **MVCパターン**: Model-View-Controllerの分離
5. **テスタビリティ**: すべてのビジネスロジックはユニットテスト可能
6. **トランザクション管理**: @Transactionalによる宣言的トランザクション

## コンポーネントとインターフェース

### 1. モデル（ドメインモデル）

#### Book（蔵書）
```java
public class Book {
    private UUID id;                    // 一意の蔵書ID
    private String isbn;                // ISBN（オプション）
    
    @NotBlank
    private String title;               // タイトル（必須）
    
    @NotBlank
    private String author;              // 著者（必須）
    
    private String publisher;           // 出版社
    private Integer publishYear;        // 出版年
    private BookStatus status;          // 状態
    private LocalDateTime createdAt;    // 登録日時
    private LocalDateTime updatedAt;    // 更新日時
    private LocalDateTime decommissionedAt;     // 除籍日時
    private String decommissionReason;          // 除籍理由
    
    // getters and setters
}

public enum BookStatus {
    AVAILABLE,      // 利用可能
    LOANED,         // 貸出中
    DECOMMISSIONED  // 除籍
}
```

#### Patron（利用者）
```java
public class Patron {
    private UUID id;                    // 一意の利用者ID
    
    @NotBlank
    private String name;                // 氏名（必須）
    
    @NotBlank
    private String contact;             // 連絡先（必須、一意）
    
    private String address;             // 住所
    private PatronStatus status;        // 状態
    private LocalDateTime createdAt;    // 登録日時
    private LocalDateTime updatedAt;    // 更新日時
    private LocalDateTime deactivatedAt;        // 無効化日時
    private String deactivationReason;          // 無効化理由
    
    // getters and setters
}

public enum PatronStatus {
    ACTIVE,     // 有効
    INACTIVE    // 無効
}
```

#### Loan（貸出記録）
```java
public class Loan {
    private UUID id;                    // 一意の貸出ID
    private UUID bookId;                // 蔵書ID
    private UUID patronId;              // 利用者ID
    private LocalDate loanDate;         // 貸出日
    private LocalDate dueDate;          // 返却予定日
    private LocalDate returnDate;       // 実際の返却日
    private Integer overdueDays;        // 延滞日数
    private LoanStatus status;          // 状態
    
    // 結合用（オプション）
    private Book book;                  // 蔵書情報
    private Patron patron;              // 利用者情報
    
    // getters and setters
}

public enum LoanStatus {
    ACTIVE,     // 貸出中
    RETURNED    // 返却済み
}
```

#### SystemConfig（システム設定）
```java
public class SystemConfig {
    private Long id;
    
    @Min(1)
    @Max(100)
    private Integer maxLoanLimit;       // 最大貸出数（1-100）
    
    @Min(1)
    @Max(365)
    private Integer loanPeriodDays;     // 貸出期間（日数、1-365）
    
    private LocalDateTime updatedAt;    // 更新日時
    private String updatedBy;           // 更新者
    
    // getters and setters
}
```

### 2. Mapperインターフェース

#### BookMapper
```java
@Mapper
public interface BookMapper {
    // 基本CRUD
    void insert(Book book);
    Book selectById(UUID id);
    List<Book> selectByIsbn(String isbn);
    List<Book> selectByTitleLike(String title);
    List<Book> selectByAuthorLike(String author);
    List<Book> selectAll();
    List<Book> selectByStatus(BookStatus status);
    List<Book> selectByStatusNot(BookStatus status);
    void update(Book book);
    void delete(UUID id);
    
    // 在庫集計
    Map<String, Object> selectInventorySummaryByIsbn(String isbn);
    
    // 統計
    long countByStatus(BookStatus status);
}
```

#### PatronMapper
```java
@Mapper
public interface PatronMapper {
    // 基本CRUD
    void insert(Patron patron);
    Patron selectById(UUID id);
    List<Patron> selectByNameLike(String name);
    Patron selectByContact(String contact);
    List<Patron> selectAll();
    List<Patron> selectByStatus(PatronStatus status);
    void update(Patron patron);
    
    // 統計
    long countByStatus(PatronStatus status);
}
```

#### LoanMapper
```java
@Mapper
public interface LoanMapper {
    // 基本CRUD
    void insert(Loan loan);
    Loan selectById(UUID id);
    List<Loan> selectByBookId(UUID bookId);
    List<Loan> selectByPatronId(UUID patronId);
    List<Loan> selectByStatus(LoanStatus status);
    List<Loan> selectByPatronIdAndStatus(@Param("patronId") UUID patronId, 
                                          @Param("status") LoanStatus status);
    void update(Loan loan);
    
    // 結合クエリ（Book, Patron情報を含む）
    Loan selectByIdWithDetails(UUID id);
    List<Loan> selectByStatusWithDetails(LoanStatus status);
    List<Loan> selectByPatronIdWithDetails(UUID patronId);
    
    // 統計・検索
    long countByPatronIdAndStatus(@Param("patronId") UUID patronId, 
                                   @Param("status") LoanStatus status);
    List<Loan> selectOverdueLoans(LocalDate date);
    long countOverdueLoans(LocalDate date);
    List<Loan> selectLoansByDateRange(@Param("startDate") LocalDate startDate, 
                                       @Param("endDate") LocalDate endDate);
    List<Loan> selectReturnsByDateRange(@Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);
}
```

#### ConfigMapper
```java
@Mapper
public interface ConfigMapper {
    SystemConfig selectConfig();  // ID=1のレコードを取得
    void update(SystemConfig config);
}
```

### 3. MyBatis XMLマッピングファイル

各Mapperインターフェースに対応するXMLファイルを作成します：

- `BookMapper.xml`: 蔵書のSQL定義
- `PatronMapper.xml`: 利用者のSQL定義
- `LoanMapper.xml`: 貸出記録のSQL定義（結合クエリを含む）
- `ConfigMapper.xml`: システム設定のSQL定義

例：BookMapper.xmlの一部
```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.library.management.mapper.BookMapper">
    
    <insert id="insert" parameterType="Book">
        INSERT INTO books (id, isbn, title, author, publisher, publish_year, 
                          status, created_at, updated_at)
        VALUES (#{id}, #{isbn}, #{title}, #{author}, #{publisher}, #{publishYear},
                #{status}, #{createdAt}, #{updatedAt})
    </insert>
    
    <select id="selectById" resultType="Book">
        SELECT * FROM books WHERE id = #{id}
    </select>
    
    <select id="selectByTitleLike" resultType="Book">
        SELECT * FROM books 
        WHERE LOWER(title) LIKE LOWER(CONCAT('%', #{title}, '%'))
        ORDER BY title
    </select>
    
    <!-- その他のクエリ -->
    
</mapper>
```

### 3. サービス層

#### BookService
蔵書管理のビジネスロジックを担当
- 蔵書の登録・検索・更新・除籍
- バリデーション
- 在庫状況の集計

#### PatronService
利用者管理のビジネスロジックを担当
- 利用者の登録・検索・更新・無効化
- バリデーション

#### LoanService
貸出管理のビジネスロジックを担当
- 貸出・返却処理
- 貸出可能性のチェック（最大貸出数、利用者状態、蔵書状態）
- 延滞計算
- 貸出履歴の取得

#### StatisticsService
統計情報の提供を担当
- 蔵書統計
- 利用者統計
- 貸出統計

#### ConfigService
システム設定の管理を担当
- 設定の取得・更新
- バリデーション

### 4. コントローラー

#### BookController
```java
@Controller
@RequestMapping("/books")
public class BookController {
    GET    /books                  - 蔵書一覧・検索画面
    GET    /books/new              - 蔵書登録画面
    POST   /books                  - 蔵書登録処理
    GET    /books/{id}             - 蔵書詳細画面
    GET    /books/{id}/edit        - 蔵書編集画面
    POST   /books/{id}             - 蔵書更新処理
    POST   /books/{id}/decommission - 蔵書除籍処理
}
```

#### PatronController
```java
@Controller
@RequestMapping("/patrons")
public class PatronController {
    GET    /patrons                - 利用者一覧・検索画面
    GET    /patrons/new            - 利用者登録画面
    POST   /patrons                - 利用者登録処理
    GET    /patrons/{id}           - 利用者詳細画面
    GET    /patrons/{id}/edit      - 利用者編集画面
    POST   /patrons/{id}           - 利用者更新処理
    POST   /patrons/{id}/deactivate - 利用者無効化処理
    GET    /patrons/{id}/loans     - 利用者貸出状況画面
}
```

#### LoanController
```java
@Controller
@RequestMapping("/loans")
public class LoanController {
    GET    /loans                  - 貸出履歴画面
    GET    /loans/active           - 貸出中一覧画面
    GET    /loans/new              - 貸出処理画面
    POST   /loans                  - 貸出処理
    POST   /loans/{id}/return      - 返却処理
}
```

#### StatisticsController
```java
@Controller
@RequestMapping("/statistics")
public class StatisticsController {
    GET    /statistics             - 統計ダッシュボード画面
}
```

#### ConfigController
```java
@Controller
@RequestMapping("/config")
public class ConfigController {
    GET    /config                 - システム設定画面
    POST   /config                 - システム設定更新処理
}
```

### 5. Thymeleafテンプレート

#### ページ構成

1. **ダッシュボード** (`/statistics`)
   - 蔵書統計（総数、利用可能、貸出中、除籍）
   - 利用者統計（総数、有効、無効）
   - 貸出統計（貸出中、延滞数）

2. **蔵書管理ページ**
   - 一覧・検索 (`/books`)
   - 登録 (`/books/new`)
   - 詳細 (`/books/{id}`)
   - 編集 (`/books/{id}/edit`)

3. **利用者管理ページ**
   - 一覧・検索 (`/patrons`)
   - 登録 (`/patrons/new`)
   - 詳細 (`/patrons/{id}`)
   - 編集 (`/patrons/{id}/edit`)
   - 貸出状況 (`/patrons/{id}/loans`)

4. **貸出管理ページ**
   - 貸出処理 (`/loans/new`)
   - 貸出中一覧 (`/loans/active`)
   - 貸出履歴 (`/loans`)

5. **設定ページ** (`/config`)
   - 最大貸出数設定
   - 貸出期間設定

#### 共通レイアウト

- **layout.html**: 共通レイアウト（ヘッダー、ナビゲーション、フッター）
- **fragments/header.html**: ヘッダー
- **fragments/nav.html**: ナビゲーションメニュー
- **fragments/footer.html**: フッター
- **fragments/pagination.html**: ページネーション
- **fragments/alert.html**: 通知・エラーメッセージ

## データモデル

### データベーススキーマ

#### テーブル定義

```sql
-- 蔵書テーブル
CREATE TABLE books (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    isbn VARCHAR(20),
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    publisher VARCHAR(255),
    publish_year INTEGER,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decommissioned_at TIMESTAMP,
    decommission_reason TEXT
);

-- 利用者テーブル
CREATE TABLE patrons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    contact VARCHAR(255) NOT NULL UNIQUE,
    address TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deactivated_at TIMESTAMP,
    deactivation_reason TEXT
);

-- 貸出記録テーブル
CREATE TABLE loans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    book_id UUID NOT NULL REFERENCES books(id),
    patron_id UUID NOT NULL REFERENCES patrons(id),
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    overdue_days INTEGER,
    status VARCHAR(20) NOT NULL
);

-- システム設定テーブル
CREATE TABLE system_config (
    id BIGSERIAL PRIMARY KEY,
    max_loan_limit INTEGER NOT NULL CHECK (max_loan_limit BETWEEN 1 AND 100),
    loan_period_days INTEGER NOT NULL CHECK (loan_period_days BETWEEN 1 AND 365),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255) NOT NULL
);
```

#### インデックス

```sql
-- 蔵書検索用インデックス
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_status ON books(status);

-- 利用者検索用インデックス
CREATE INDEX idx_patrons_name ON patrons(name);
CREATE INDEX idx_patrons_contact ON patrons(contact);
CREATE INDEX idx_patrons_status ON patrons(status);

-- 貸出記録検索用インデックス
CREATE INDEX idx_loans_book_id ON loans(book_id);
CREATE INDEX idx_loans_patron_id ON loans(patron_id);
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_loans_due_date ON loans(due_date);
CREATE INDEX idx_loans_loan_date ON loans(loan_date);
CREATE INDEX idx_loans_return_date ON loans(return_date);
```

#### 初期データ

```sql
-- デフォルトシステム設定
INSERT INTO system_config (id, max_loan_limit, loan_period_days, updated_by)
VALUES (1, 5, 14, 'system');
```

### データの整合性

1. **参照整合性**: 外部キー制約により、貸出記録は有効な蔵書IDと利用者IDを参照する
2. **状態整合性**: アプリケーション層で蔵書の状態と貸出記録の状態の一致を保証
3. **一意性**: UNIQUE制約により、利用者の連絡先の一意性を保証
4. **チェック制約**: システム設定の値範囲をデータベースレベルで保証

### 変更履歴の記録

要件5.4および11.3で求められる「変更履歴の記録」は、以下の方法で実現します：

**設計判断**: 本システムでは、変更履歴を`updatedAt`タイムスタンプで記録します。これにより、最終更新日時を追跡できます。

**理由**: 
- MVPとして、完全な監査ログ（誰が、いつ、何を変更したか）よりも、シンプルな更新日時の記録で十分と判断
- `updatedAt`フィールドは、レコードが変更されたことを示す基本的な履歴情報を提供
- 将来的に詳細な監査ログが必要になった場合は、別途audit_logテーブルを追加することで拡張可能

**実装**:
- 蔵書と利用者のモデルに`updatedAt`フィールドを含める
- 更新処理時に自動的に現在日時を設定
- データベーストリガーまたはアプリケーション層で更新日時を管理

## 正確性プロパティ

*プロパティとは、システムの全ての有効な実行において真であるべき特性や動作のことです。プロパティは、人間が読める仕様と機械で検証可能な正確性保証の橋渡しとなります。*


### 蔵書管理プロパティ

Property 1: 蔵書登録の不変条件
*任意の*有効な書籍情報（タイトルと著者を含む）に対して、登録処理を実行すると、一意のIDが割り当てられ、createdAtが設定され、初期状態がAVAILABLEになる
**Validates: Requirements 1.1, 1.4, 1.5**

Property 2: 必須項目バリデーション
*任意の*タイトルまたは著者が空の書籍情報に対して、登録処理は拒否される
**Validates: Requirements 1.2**

Property 3: 同一ISBN複数登録
*任意の*ISBNに対して、同じISBNを持つ書籍を複数回登録すると、それぞれ異なる一意のIDが割り当てられる
**Validates: Requirements 1.3**

Property 4: タイトル検索の部分一致
*任意の*検索クエリに対して、タイトル検索の結果は全て検索クエリを部分文字列として含む
**Validates: Requirements 2.1**

Property 5: 著者検索の完全性
*任意の*著者名に対して、著者検索の結果は指定した著者名を持つ全ての蔵書を含む
**Validates: Requirements 2.2**

Property 6: ISBN検索の完全性
*任意の*ISBNに対して、ISBN検索の結果は指定したISBNを持つ全ての蔵書を含む
**Validates: Requirements 2.3**

Property 7: ID検索の一意性
*任意の*存在する蔵書IDに対して、ID検索は該当する蔵書を正確に返す
**Validates: Requirements 2.4**

Property 8: 検索結果のソート
*任意の*複数の蔵書を返す検索に対して、結果はタイトルの昇順でソートされている
**Validates: Requirements 2.5**

Property 9: 在庫集計の正確性
*任意の*同一ISBN を持つ蔵書群に対して、集計結果の総冊数は該当する蔵書の数と等しく、利用可能冊数+貸出中冊数+除籍冊数=総冊数が成り立つ
**Validates: Requirements 2.6, 2.7**

Property 10: 蔵書更新の不変条件
*任意の*有効な蔵書情報の変更に対して、更新処理を実行すると、変更が保存され、updatedAtが更新される
**Validates: Requirements 5.1, 5.4**

Property 11: 更新時の必須項目バリデーション
*任意の*タイトルまたは著者を空にする更新に対して、更新処理は拒否される
**Validates: Requirements 5.2**

Property 12: 貸出中蔵書の更新可能性
*任意の*貸出中（status=LOANED）の蔵書に対して、情報更新後も状態はLOANEDのまま維持される
**Validates: Requirements 5.3**

Property 13: 除籍処理の状態変更
*任意の*利用可能（status=AVAILABLE）の蔵書に対して、除籍処理を実行すると、状態がDECOMMISSIONEDに変更され、除籍日時と理由が記録される
**Validates: Requirements 6.1, 6.3**

Property 14: 貸出中蔵書の除籍拒否
*任意の*貸出中（status=LOANED）の蔵書に対して、除籍処理は拒否される
**Validates: Requirements 6.2**

Property 15: 除籍蔵書の検索除外
*任意の*検索クエリに対して、通常の検索結果には除籍（status=DECOMMISSIONED）の蔵書は含まれない
**Validates: Requirements 6.4**

### 貸出管理プロパティ

Property 16: 貸出処理の不変条件
*任意の*利用可能な蔵書と有効な利用者に対して、貸出処理を実行すると、蔵書の状態がLOANEDに変更され、貸出記録が作成され、貸出日・返却予定日・利用者IDが記録される
**Validates: Requirements 3.1, 3.3**

Property 17: 貸出中蔵書の貸出拒否
*任意の*貸出中（status=LOANED）の蔵書に対して、貸出処理は拒否される
**Validates: Requirements 3.2**

Property 18: 返却予定日の自動計算
*任意の*貸出処理に対して、返却予定日は貸出日+設定された貸出期間（日数）として計算される
**Validates: Requirements 3.4**

Property 19: 最大貸出数制限
*任意の*利用者に対して、現在の貸出数が設定された最大貸出数に達している場合、新たな貸出処理は拒否される
**Validates: Requirements 3.6**

Property 20: 返却処理の不変条件
*任意の*貸出中の蔵書に対して、返却処理を実行すると、蔵書の状態がAVAILABLEに変更され、貸出記録に返却日が記録され、貸出記録の状態がRETURNEDになる
**Validates: Requirements 4.1, 4.3**

Property 21: 非貸出中蔵書の返却拒否
*任意の*貸出中でない（status≠LOANED）蔵書に対して、返却処理は拒否される
**Validates: Requirements 4.2**

Property 22: 延滞日数の計算
*任意の*返却処理に対して、返却日が返却予定日より後の場合、延滞日数は（返却日-返却予定日）として正しく計算される
**Validates: Requirements 4.4**

Property 23: 蔵書別貸出履歴の完全性
*任意の*蔵書IDに対して、貸出履歴検索の結果は指定した蔵書IDを持つ全ての貸出記録を含む
**Validates: Requirements 7.1**

Property 24: 利用者別貸出履歴の完全性
*任意の*利用者IDに対して、貸出履歴検索の結果は指定した利用者IDを持つ全ての貸出記録を含む
**Validates: Requirements 7.2**

Property 25: 貸出履歴の必須情報
*任意の*貸出履歴に対して、貸出日、返却予定日、実際の返却日（返却済みの場合）、延滞情報が含まれる
**Validates: Requirements 7.3**

Property 26: 貸出履歴のソート
*任意の*複数の貸出記録を返す履歴検索に対して、結果は貸出日の降順（新しい順）でソートされている
**Validates: Requirements 7.4**

Property 27: 貸出中一覧の完全性
*任意の*時点において、貸出中一覧は現在貸出中（status=ACTIVE）の全ての貸出記録を含む
**Validates: Requirements 8.1**

Property 28: 貸出中一覧の必須情報
*任意の*貸出中一覧の各項目に対して、返却予定日と経過日数が含まれる
**Validates: Requirements 8.2**

Property 29: 延滞の識別
*任意の*貸出記録に対して、現在日時が返却予定日より後の場合、延滞として識別される
**Validates: Requirements 8.3**

Property 30: 貸出中一覧のソート
*任意の*貸出中一覧に対して、結果は返却予定日の昇順でソートされている
**Validates: Requirements 8.4**

### 利用者管理プロパティ

Property 31: 利用者登録の不変条件
*任意の*有効な利用者情報（氏名と連絡先を含む）に対して、登録処理を実行すると、一意のIDが割り当てられ、createdAtが設定され、初期状態がACTIVEになる
**Validates: Requirements 9.1, 9.3, 9.4**

Property 32: 利用者必須項目バリデーション
*任意の*氏名または連絡先が空の利用者情報に対して、登録処理は拒否される
**Validates: Requirements 9.2**

Property 33: 利用者ID検索の一意性
*任意の*存在する利用者IDに対して、ID検索は該当する利用者を正確に返す
**Validates: Requirements 10.1**

Property 34: 氏名検索の部分一致
*任意の*検索クエリに対して、氏名検索の結果は全て検索クエリを部分文字列として含む
**Validates: Requirements 10.2**

Property 35: 連絡先検索の完全一致
*任意の*連絡先に対して、連絡先検索は該当する利用者を正確に返す
**Validates: Requirements 10.3**

Property 36: 利用者検索結果のソート
*任意の*複数の利用者を返す検索に対して、結果は氏名の昇順でソートされている
**Validates: Requirements 10.4**

Property 37: 利用者更新の不変条件
*任意の*有効な利用者情報の変更に対して、更新処理を実行すると、変更が保存され、updatedAtが更新される
**Validates: Requirements 11.1, 11.3**

Property 38: 利用者更新時の必須項目バリデーション
*任意の*氏名または連絡先を空にする更新に対して、更新処理は拒否される
**Validates: Requirements 11.2**

Property 39: 利用者無効化の状態変更
*任意の*有効（status=ACTIVE）な利用者に対して、無効化処理を実行すると、状態がINACTIVEに変更され、無効化日時と理由が記録される
**Validates: Requirements 12.1, 12.3**

Property 40: 貸出中利用者の無効化拒否
*任意の*利用者に対して、現在貸出中の書籍がある場合、無効化処理は拒否される
**Validates: Requirements 12.2**

Property 41: 無効利用者の貸出拒否
*任意の*無効（status=INACTIVE）な利用者に対して、貸出処理は拒否される
**Validates: Requirements 12.4**

Property 42: 利用者別貸出状況の完全性
*任意の*利用者IDに対して、貸出状況検索の結果は指定した利用者が現在借りている（status=ACTIVE）全ての蔵書を含む
**Validates: Requirements 13.1**

Property 43: 利用者貸出状況の必須情報
*任意の*利用者の貸出状況の各項目に対して、返却予定日と経過日数が含まれる
**Validates: Requirements 13.2**

Property 44: 利用者延滞の識別
*任意の*利用者の貸出記録に対して、現在日時が返却予定日より後の場合、延滞として識別される
**Validates: Requirements 13.3**

Property 45: 利用者貸出状況のソート
*任意の*利用者の貸出状況に対して、結果は貸出日の降順でソートされている
**Validates: Requirements 13.4**

### 統計・設定プロパティ

Property 46: 蔵書統計の正確性
*任意の*時点において、総蔵書数=利用可能数+貸出中数+除籍数が成り立つ
**Validates: Requirements 14.1**

Property 47: 延滞統計の正確性
*任意の*時点において、延滞数は現在日時が返却予定日より後の貸出中記録の数と等しい
**Validates: Requirements 14.2**

Property 48: 期間別統計の正確性
*任意の*期間に対して、貸出件数はその期間内に作成された貸出記録の数と等しく、返却件数はその期間内に返却された貸出記録の数と等しい
**Validates: Requirements 14.3**

Property 49: 利用者統計の正確性
*任意の*時点において、総利用者数=有効利用者数+無効利用者数が成り立つ
**Validates: Requirements 14.4**

Property 50: 最大貸出数設定の適用
*任意の*最大貸出数の変更に対して、変更後の貸出処理では新しい最大貸出数が適用される
**Validates: Requirements 15.1**

Property 51: 最大貸出数のバリデーション
*任意の*0以下または100を超える最大貸出数の設定に対して、変更処理は拒否される
**Validates: Requirements 15.2**

Property 52: 貸出期間設定の適用
*任意の*貸出期間の変更に対して、変更後の貸出処理では新しい貸出期間が適用される
**Validates: Requirements 15.3**

Property 53: 貸出期間のバリデーション
*任意の*0以下または365を超える貸出期間の設定に対して、変更処理は拒否される
**Validates: Requirements 15.4**

Property 54: 設定変更の記録
*任意の*システム設定の変更に対して、変更日時と変更者が記録される
**Validates: Requirements 15.5**

## エラーハンドリング

### エラーの分類

1. **バリデーションエラー**: 入力データが要件を満たさない場合
   - 必須項目の欠落
   - 範囲外の値
   - 不正なフォーマット

2. **ビジネスルールエラー**: ビジネスロジックの制約違反
   - 貸出中の蔵書への貸出試行
   - 最大貸出数超過
   - 無効な利用者への貸出試行

3. **データ整合性エラー**: データの整合性が保たれない場合
   - 存在しないIDの参照
   - 重複する一意キー

4. **システムエラー**: システムレベルのエラー
   - ファイルI/Oエラー
   - JSONパースエラー

### エラーハンドリング戦略

1. **早期検証**: 処理の最初にバリデーションを実行
2. **明確なエラーメッセージ**: ユーザーが理解できるエラーメッセージを提供
3. **ロールバック**: エラー発生時はデータを変更前の状態に戻す
4. **ログ記録**: エラーの詳細をログに記録（将来の拡張）

### エラーレスポンス形式

```typescript
interface ErrorResponse {
  success: false;
  error: {
    code: string;        // エラーコード
    message: string;     // ユーザー向けメッセージ
    details?: any;       // 詳細情報（オプション）
  };
}

interface SuccessResponse<T> {
  success: true;
  data: T;
}

type Result<T> = SuccessResponse<T> | ErrorResponse;
```

## テスト戦略

### 二重テストアプローチ

本システムでは、ユニットテストとプロパティベーステストの両方を使用します：

- **ユニットテスト**: 特定の例、エッジケース、エラー条件を検証
- **プロパティベーステスト**: 全ての入力に対して成り立つべき普遍的なプロパティを検証

両者は補完的であり、ユニットテストは具体的なバグを捕捉し、プロパティベーステストは一般的な正確性を検証します。

### プロパティベーステスト

#### テストライブラリ

Javaの**jqwik**ライブラリを使用します。

#### テスト設定

- 各プロパティベーステストは最低100回の反復を実行（`@Property(tries = 100)`）
- 各テストには設計書のプロパティ番号を明示的に参照するコメントを付与
- コメント形式: `// Feature: library-book-management, Property X: <property_text>`
- 各正確性プロパティは単一のプロパティベーステストとして実装

#### テスト対象

設計書の正確性プロパティセクションで定義された全54個のプロパティをテストします。

### ユニットテスト

#### テスト対象

- リポジトリの基本的なCRUD操作
- サービス層のビジネスロジック
- バリデーション
- エラーハンドリング
- エッジケース（空のリスト、境界値など）

#### テストフレームワーク

- **JUnit 5**: Javaのテストフレームワーク
- **Mockito**: モックフレームワーク
- **Spring Boot Test**: 統合テスト

### テストカバレッジ目標

- ビジネスロジック: 90%以上
- リポジトリ層: 80%以上
- 全体: 80%以上

### テストデータ生成

プロパティベーステストでは、以下のようなジェネレータを作成します：

```java
// 蔵書のジェネレータ
@Provide
Arbitrary<Book> books() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofMinLength(1),  // title
        Arbitraries.strings().alpha().ofMinLength(1),  // author
        Arbitraries.strings().alpha().optional(),      // isbn
        Arbitraries.strings().alpha().optional(),      // publisher
        Arbitraries.integers().between(1000, 2100).optional() // publishYear
    ).as((title, author, isbn, publisher, year) -> {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn.orElse(null));
        book.setPublisher(publisher.orElse(null));
        book.setPublishYear(year.orElse(null));
        book.setStatus(BookStatus.AVAILABLE);
        return book;
    });
}

// 利用者のジェネレータ
@Provide
Arbitrary<Patron> patrons() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofMinLength(1),  // name
        Arbitraries.strings().alpha().ofMinLength(1),  // contact
        Arbitraries.strings().alpha().optional()       // address
    ).as((name, contact, address) -> {
        Patron patron = new Patron();
        patron.setName(name);
        patron.setContact(contact);
        patron.setAddress(address.orElse(null));
        patron.setStatus(PatronStatus.ACTIVE);
        return patron;
    });
}
```

## 実装技術スタック

### フレームワーク

- **Spring Boot 3.x**: アプリケーションフレームワーク
- **Spring MVC**: Webフレームワーク
- **MyBatis 3.x**: SQLマッパーフレームワーク
- **MyBatis Spring Boot Starter**: Spring BootとMyBatisの統合
- **Thymeleaf**: テンプレートエンジン

### 言語

- **Java 17+**: プログラミング言語

### データベース

- **PostgreSQL 14+**: リレーショナルデータベース
- **HikariCP**: コネクションプール

### バリデーション

- **Spring Validation**: Bean Validation (JSR-380)
- **Hibernate Validator**: バリデーション実装

### テスト

- **JUnit 5**: ユニットテストフレームワーク
- **jqwik**: プロパティベーステストライブラリ（Java用fast-check相当）
- **Mockito**: モックフレームワーク
- **Spring Boot Test**: 統合テスト
- **H2 Database**: テスト用インメモリDB
- **MyBatis Test**: MyBatisテストサポート

### ビルドツール

- **Maven** または **Gradle**: ビルド・依存性管理

### フロントエンド

- **Bootstrap 5**: CSSフレームワーク
- **jQuery**: JavaScript（オプション）
- **Thymeleaf Layout Dialect**: レイアウト管理

## セキュリティ考慮事項

1. **入力バリデーション**: 全ての入力を検証し、インジェクション攻撃を防ぐ
2. **ファイルパス検証**: ファイルパスのトラバーサル攻撃を防ぐ
3. **データ検証**: JSONデータの構造を検証
4. **エラー情報の制限**: エラーメッセージに機密情報を含めない

## パフォーマンス考慮事項

1. **インメモリキャッシュ**: 頻繁にアクセスされるデータをメモリにキャッシュ
2. **遅延読み込み**: 必要な時にのみデータを読み込む
3. **インデックス**: 検索性能向上のため、メモリ内インデックスを構築
4. **バッチ処理**: 複数の操作をまとめて実行

## 拡張性

将来の拡張を考慮した設計：

1. **データベース移行**: リポジトリパターンにより、JSONからデータベースへの移行が容易
2. **Web API**: サービス層を再利用してREST APIを構築可能
3. **認証・認可**: 図書館員の権限管理を追加可能
4. **通知機能**: 返却期限のリマインダーなど
5. **予約機能**: 貸出中の書籍の予約
6. **罰金管理**: 延滞に対する罰金計算

## 開発フロー

1. **プロジェクト構造の設定**: Spring Bootプロジェクトのセットアップ
2. **データベースの設定**: PostgreSQLのセットアップとスキーマ作成
3. **モデルの実装**: ドメインモデル（POJOクラス）
4. **Mapper層の実装**: MyBatis MapperインターフェースとXMLマッピングファイル
5. **サービス層の実装**: ビジネスロジック
6. **プロパティベーステストの実装**: 正確性プロパティの検証
7. **ユニットテストの実装**: 個別機能の検証
8. **コントローラーの実装**: MVCコントローラー
9. **Thymeleafテンプレートの実装**: ビュー層
10. **統合テスト**: エンドツーエンドのテスト
11. **ドキュメント作成**: ユーザーマニュアルと開発者ドキュメント

## プロジェクト構造

```
library-management/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/library/management/
│   │   │       ├── LibraryManagementApplication.java
│   │   │       ├── model/           # モデル（ドメインモデル）
│   │   │       │   ├── Book.java
│   │   │       │   ├── Patron.java
│   │   │       │   ├── Loan.java
│   │   │       │   ├── SystemConfig.java
│   │   │       │   ├── BookStatus.java
│   │   │       │   ├── PatronStatus.java
│   │   │       │   └── LoanStatus.java
│   │   │       ├── mapper/          # MyBatis Mapper
│   │   │       │   ├── BookMapper.java
│   │   │       │   ├── PatronMapper.java
│   │   │       │   ├── LoanMapper.java
│   │   │       │   └── ConfigMapper.java
│   │   │       ├── service/         # サービス層
│   │   │       │   ├── BookService.java
│   │   │       │   ├── PatronService.java
│   │   │       │   ├── LoanService.java
│   │   │       │   ├── StatisticsService.java
│   │   │       │   └── ConfigService.java
│   │   │       ├── controller/      # コントローラー
│   │   │       │   ├── BookController.java
│   │   │       │   ├── PatronController.java
│   │   │       │   ├── LoanController.java
│   │   │       │   ├── StatisticsController.java
│   │   │       │   └── ConfigController.java
│   │   │       ├── dto/             # データ転送オブジェクト
│   │   │       ├── exception/       # カスタム例外
│   │   │       └── util/            # ユーティリティ
│   │   └── resources/
│   │       ├── application.properties  # 設定ファイル
│   │       ├── schema.sql              # DDL
│   │       ├── data.sql                # 初期データ
│   │       ├── mybatis/                # MyBatis設定
│   │       │   ├── mybatis-config.xml  # MyBatis設定ファイル
│   │       │   └── mapper/             # XMLマッピングファイル
│   │       │       ├── BookMapper.xml
│   │       │       ├── PatronMapper.xml
│   │       │       ├── LoanMapper.xml
│   │       │       └── ConfigMapper.xml
│   │       ├── templates/              # Thymeleafテンプレート
│   │       │   ├── layout.html
│   │       │   ├── fragments/
│   │       │   │   ├── header.html
│   │       │   │   ├── nav.html
│   │       │   │   ├── footer.html
│   │       │   │   ├── pagination.html
│   │       │   │   └── alert.html
│   │       │   ├── books/
│   │       │   │   ├── list.html
│   │       │   │   ├── form.html
│   │       │   │   └── detail.html
│   │       │   ├── patrons/
│   │       │   │   ├── list.html
│   │       │   │   ├── form.html
│   │       │   │   ├── detail.html
│   │       │   │   └── loans.html
│   │       │   ├── loans/
│   │       │   │   ├── form.html
│   │       │   │   ├── active.html
│   │       │   │   └── history.html
│   │       │   ├── statistics/
│   │       │   │   └── dashboard.html
│   │       │   └── config/
│   │       │       └── form.html
│   │       └── static/                 # 静的リソース
│   │           ├── css/
│   │           ├── js/
│   │           └── images/
│   └── test/
│       ├── java/
│       │   └── com/library/management/
│       │       ├── service/            # サービステスト
│       │       ├── mapper/             # Mapperテスト
│       │       ├── controller/         # コントローラーテスト
│       │       └── property/           # プロパティベーステスト
│       └── resources/
│           └── application-test.properties
├── pom.xml (or build.gradle)
└── README.md
```
