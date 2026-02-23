# 実装計画: 図書館蔵書管理システム

## 概要

本実装計画は、図書館蔵書管理システムの要件定義書と設計書に基づいて作成されています。Spring Boot、MyBatis、PostgreSQL、Thymeleafを使用した3層Webアプリケーションとして実装します。

## タスク

- [x] 1. プロジェクト構造とコア設定のセットアップ
  - Spring Bootプロジェクトの初期化（Java 17、Maven）
  - 依存関係の追加（Spring Boot Web, MyBatis, PostgreSQL, Thymeleaf, Validation, jqwik, JUnit 5）
  - application.propertiesの設定（データベース接続、MyBatis設定）
  - プロジェクトディレクトリ構造の作成
  - _Requirements: 全体_

- [x] 2. データベーススキーマとモデルの実装

  - [x] 2.1 データベーススキーマの作成
    - schema.sqlの作成（books, patrons, loans, system_configテーブル）
    - インデックスの定義
    - 外部キー制約の設定
    - _Requirements: 1.1, 9.1_

  - [x] 2.2 Enumクラスの実装
    - BookStatus enum（AVAILABLE, LOANED, DECOMMISSIONED）
    - PatronStatus enum（ACTIVE, INACTIVE）
    - LoanStatus enum（ACTIVE, RETURNED）
    - _Requirements: 1.5, 9.4_

  - [x] 2.3 ドメインモデルの実装
    - Bookモデル（バリデーションアノテーション含む）
    - Patronモデル（バリデーションアノテーション含む）
    - Loanモデル
    - SystemConfigモデル（バリデーションアノテーション含む）
    - _Requirements: 1.1, 1.2, 9.1, 9.2, 15.2, 15.4_

  - [x]* 2.4 モデルのプロパティテスト
    - **Property 1: 蔵書登録の不変条件**
    - **Validates: Requirements 1.1, 1.4, 1.5**

  - [x]* 2.5 モデルのプロパティテスト
    - **Property 2: 必須項目バリデーション**
    - **Validates: Requirements 1.2**

  - [x]* 2.6 モデルのプロパティテスト
    - **Property 32: 利用者必須項目バリデーション**
    - **Validates: Requirements 9.2**

- [x] 3. MyBatis Mapperインターフェースの実装

  - [x] 3.1 BookMapperインターフェースとXMLの実装
    - 基本CRUD操作（insert, selectById, selectAll, update, delete）
    - 検索メソッド（selectByIsbn, selectByTitleLike, selectByAuthorLike）
    - 状態別検索（selectByStatus, selectByStatusNot）
    - 在庫集計（selectInventorySummaryByIsbn）
    - 統計（countByStatus）
    - _Requirements: 1.1, 2.1, 2.2, 2.3, 2.4, 2.6, 2.7_

  - [x] 3.2 PatronMapperインターフェースとXMLの実装
    - 基本CRUD操作（insert, selectById, selectAll, update）
    - 検索メソッド（selectByNameLike, selectByContact）
    - 状態別検索（selectByStatus）
    - 統計（countByStatus）
    - _Requirements: 9.1, 10.1, 10.2, 10.3_

  - [x] 3.3 LoanMapperインターフェースとXMLの実装
    - 基本CRUD操作（insert, selectById, update）
    - 検索メソッド（selectByBookId, selectByPatronId, selectByStatus）
    - 結合クエリ（selectByIdWithDetails, selectByStatusWithDetails, selectByPatronIdWithDetails）
    - 統計・検索（countByPatronIdAndStatus, selectOverdueLoans, countOverdueLoans）
    - 期間別検索（selectLoansByDateRange, selectReturnsByDateRange）
    - _Requirements: 3.1, 3.3, 7.1, 7.2, 8.1, 14.2, 14.3_

  - [x] 3.4 ConfigMapperインターフェースとXMLの実装
    - selectConfig（ID=1のレコード取得）
    - update（設定更新）
    - _Requirements: 15.1, 15.3_

  - [x]* 3.5 Mapperのユニットテスト
    - H2インメモリDBを使用したMapperテスト
    - 各Mapperの基本CRUD操作のテスト
    - 検索メソッドのテスト
    - _Requirements: 全Mapper関連要件_

- [x] 4. サービス層の実装 - BookService

  - [x] 4.1 BookServiceの基本機能実装
    - 蔵書登録（registerBook）
    - 蔵書検索（findById, findByIsbn, findByTitle, findByAuthor, findAll）
    - 蔵書更新（updateBook）
    - 蔵書除籍（decommissionBook）
    - 在庫集計（getInventorySummary）
    - バリデーションロジック
    - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 5.1, 5.2, 5.3, 6.1, 6.2, 6.3, 6.4_

  - [x]* 4.2 BookServiceのプロパティテスト
    - **Property 3: 同一ISBN複数登録**
    - **Validates: Requirements 1.3**

  - [x]* 4.3 BookServiceのプロパティテスト
    - **Property 4: タイトル検索の部分一致**
    - **Validates: Requirements 2.1**

  - [x]* 4.4 BookServiceのプロパティテスト
    - **Property 5: 著者検索の完全性**
    - **Validates: Requirements 2.2**

  - [x]* 4.5 BookServiceのプロパティテスト
    - **Property 6: ISBN検索の完全性**
    - **Validates: Requirements 2.3**

  - [x]* 4.6 BookServiceのプロパティテスト
    - **Property 7: ID検索の一意性**
    - **Validates: Requirements 2.4**

  - [x]* 4.7 BookServiceのプロパティテスト
    - **Property 8: 検索結果のソート**
    - **Validates: Requirements 2.5**

  - [x]* 4.8 BookServiceのプロパティテスト
    - **Property 9: 在庫集計の正確性**
    - **Validates: Requirements 2.6, 2.7**

  - [x]* 4.9 BookServiceのプロパティテスト
    - **Property 10: 蔵書更新の不変条件**
    - **Validates: Requirements 5.1, 5.4**

  - [x]* 4.10 BookServiceのプロパティテスト
    - **Property 11: 更新時の必須項目バリデーション**
    - **Validates: Requirements 5.2**

  - [x]* 4.11 BookServiceのプロパティテスト
    - **Property 12: 貸出中蔵書の更新可能性**
    - **Validates: Requirements 5.3**

  - [x]* 4.12 BookServiceのプロパティテスト
    - **Property 13: 除籍処理の状態変更**
    - **Validates: Requirements 6.1, 6.3**

  - [x]* 4.13 BookServiceのプロパティテスト
    - **Property 14: 貸出中蔵書の除籍拒否**
    - **Validates: Requirements 6.2**

  - [x]* 4.14 BookServiceのプロパティテスト
    - **Property 15: 除籍蔵書の検索除外**
    - **Validates: Requirements 6.4**

- [x] 5. サービス層の実装 - PatronService

  - [x] 5.1 PatronServiceの基本機能実装
    - 利用者登録（registerPatron）
    - 利用者検索（findById, findByName, findByContact, findAll）
    - 利用者更新（updatePatron）
    - 利用者無効化（deactivatePatron）
    - バリデーションロジック
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 10.1, 10.2, 10.3, 10.4, 11.1, 11.2, 11.3, 12.1, 12.2, 12.3_

  - [ ]* 5.2 PatronServiceのプロパティテスト
    - **Property 31: 利用者登録の不変条件**
    - **Validates: Requirements 9.1, 9.3, 9.4**

  - [ ]* 5.3 PatronServiceのプロパティテスト
    - **Property 33: 利用者ID検索の一意性**
    - **Validates: Requirements 10.1**

  - [ ]* 5.4 PatronServiceのプロパティテスト
    - **Property 34: 氏名検索の部分一致**
    - **Validates: Requirements 10.2**

  - [ ]* 5.5 PatronServiceのプロパティテスト
    - **Property 35: 連絡先検索の完全一致**
    - **Validates: Requirements 10.3**

  - [ ]* 5.6 PatronServiceのプロパティテスト
    - **Property 36: 利用者検索結果のソート**
    - **Validates: Requirements 10.4**

  - [ ]* 5.7 PatronServiceのプロパティテスト
    - **Property 37: 利用者更新の不変条件**
    - **Validates: Requirements 11.1, 11.3**

  - [ ]* 5.8 PatronServiceのプロパティテスト
    - **Property 38: 利用者更新時の必須項目バリデーション**
    - **Validates: Requirements 11.2**

  - [ ]* 5.9 PatronServiceのプロパティテスト
    - **Property 39: 利用者無効化の状態変更**
    - **Validates: Requirements 12.1, 12.3**

  - [ ]* 5.10 PatronServiceのプロパティテスト
    - **Property 40: 貸出中利用者の無効化拒否**
    - **Validates: Requirements 12.2**

- [x] 6. サービス層の実装 - ConfigService

  - [x] 6.1 ConfigServiceの基本機能実装
    - 設定取得（getConfig）
    - 設定更新（updateConfig）
    - バリデーションロジック
    - _Requirements: 15.1, 15.2, 15.3, 15.4, 15.5_

  - [ ]* 6.2 ConfigServiceのプロパティテスト
    - **Property 50: 最大貸出数設定の適用**
    - **Validates: Requirements 15.1**

  - [ ]* 6.3 ConfigServiceのプロパティテスト
    - **Property 51: 最大貸出数のバリデーション**
    - **Validates: Requirements 15.2**

  - [ ]* 6.4 ConfigServiceのプロパティテスト
    - **Property 52: 貸出期間設定の適用**
    - **Validates: Requirements 15.3**

  - [ ]* 6.5 ConfigServiceのプロパティテスト
    - **Property 53: 貸出期間のバリデーション**
    - **Validates: Requirements 15.4**

  - [ ]* 6.6 ConfigServiceのプロパティテスト
    - **Property 54: 設定変更の記録**
    - **Validates: Requirements 15.5**

- [x] 7. サービス層の実装 - LoanService

  - [x] 7.1 LoanServiceの基本機能実装
    - 貸出処理（loanBook）
    - 返却処理（returnBook）
    - 貸出履歴取得（getLoanHistory, getLoanHistoryByBook, getLoanHistoryByPatron）
    - 貸出中一覧取得（getActiveLoans）
    - 利用者貸出状況取得（getPatronLoans）
    - 延滞計算ロジック
    - 貸出可能性チェック（最大貸出数、利用者状態、蔵書状態）
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 4.1, 4.2, 4.3, 4.4, 4.5, 7.1, 7.2, 7.3, 7.4, 8.1, 8.2, 8.3, 8.4, 12.4, 13.1, 13.2, 13.3, 13.4_

  - [ ]* 7.2 LoanServiceのプロパティテスト
    - **Property 16: 貸出処理の不変条件**
    - **Validates: Requirements 3.1, 3.3**

  - [ ]* 7.3 LoanServiceのプロパティテスト
    - **Property 17: 貸出中蔵書の貸出拒否**
    - **Validates: Requirements 3.2**

  - [ ]* 7.4 LoanServiceのプロパティテスト
    - **Property 18: 返却予定日の自動計算**
    - **Validates: Requirements 3.4**

  - [ ]* 7.5 LoanServiceのプロパティテスト
    - **Property 19: 最大貸出数制限**
    - **Validates: Requirements 3.6**

  - [ ]* 7.6 LoanServiceのプロパティテスト
    - **Property 20: 返却処理の不変条件**
    - **Validates: Requirements 4.1, 4.3**

  - [ ]* 7.7 LoanServiceのプロパティテスト
    - **Property 21: 非貸出中蔵書の返却拒否**
    - **Validates: Requirements 4.2**

  - [ ]* 7.8 LoanServiceのプロパティテスト
    - **Property 22: 延滞日数の計算**
    - **Validates: Requirements 4.4**

  - [ ]* 7.9 LoanServiceのプロパティテスト
    - **Property 23: 蔵書別貸出履歴の完全性**
    - **Validates: Requirements 7.1**

  - [ ]* 7.10 LoanServiceのプロパティテスト
    - **Property 24: 利用者別貸出履歴の完全性**
    - **Validates: Requirements 7.2**

  - [ ]* 7.11 LoanServiceのプロパティテスト
    - **Property 25: 貸出履歴の必須情報**
    - **Validates: Requirements 7.3**

  - [ ]* 7.12 LoanServiceのプロパティテスト
    - **Property 26: 貸出履歴のソート**
    - **Validates: Requirements 7.4**

  - [ ]* 7.13 LoanServiceのプロパティテスト
    - **Property 27: 貸出中一覧の完全性**
    - **Validates: Requirements 8.1**

  - [ ]* 7.14 LoanServiceのプロパティテスト
    - **Property 28: 貸出中一覧の必須情報**
    - **Validates: Requirements 8.2**

  - [ ]* 7.15 LoanServiceのプロパティテスト
    - **Property 29: 延滞の識別**
    - **Validates: Requirements 8.3**

  - [ ]* 7.16 LoanServiceのプロパティテスト
    - **Property 30: 貸出中一覧のソート**
    - **Validates: Requirements 8.4**

  - [ ]* 7.17 LoanServiceのプロパティテスト
    - **Property 41: 無効利用者の貸出拒否**
    - **Validates: Requirements 12.4**

  - [ ]* 7.18 LoanServiceのプロパティテスト
    - **Property 42: 利用者別貸出状況の完全性**
    - **Validates: Requirements 13.1**

  - [ ]* 7.19 LoanServiceのプロパティテスト
    - **Property 43: 利用者貸出状況の必須情報**
    - **Validates: Requirements 13.2**

  - [ ]* 7.20 LoanServiceのプロパティテスト
    - **Property 44: 利用者延滞の識別**
    - **Validates: Requirements 13.3**

  - [ ]* 7.21 LoanServiceのプロパティテスト
    - **Property 45: 利用者貸出状況のソート**
    - **Validates: Requirements 13.4**

- [x] 8. サービス層の実装 - StatisticsService

  - [x] 8.1 StatisticsServiceの基本機能実装
    - 蔵書統計取得（getBookStatistics）
    - 利用者統計取得（getPatronStatistics）
    - 貸出統計取得（getLoanStatistics）
    - 延滞統計取得（getOverdueStatistics）
    - 期間別統計取得（getStatisticsByDateRange）
    - _Requirements: 14.1, 14.2, 14.3, 14.4_

  - [ ]* 8.2 StatisticsServiceのプロパティテスト
    - **Property 46: 蔵書統計の正確性**
    - **Validates: Requirements 14.1**

  - [ ]* 8.3 StatisticsServiceのプロパティテスト
    - **Property 47: 延滞統計の正確性**
    - **Validates: Requirements 14.2**

  - [ ]* 8.4 StatisticsServiceのプロパティテスト
    - **Property 48: 期間別統計の正確性**
    - **Validates: Requirements 14.3**

  - [ ]* 8.5 StatisticsServiceのプロパティテスト
    - **Property 49: 利用者統計の正確性**
    - **Validates: Requirements 14.4**

- [x] 9. チェックポイント - サービス層テストの実行
  - 全てのサービス層テストが通過することを確認し、問題があれば質問する

- [ ] 10. コントローラー層の実装 - BookController

  - [x] 10.1 BookControllerの実装
    - GET /books（一覧・検索画面）
    - GET /books/new（登録画面）
    - POST /books（登録処理）
    - GET /books/{id}（詳細画面）
    - GET /books/{id}/edit（編集画面）
    - POST /books/{id}（更新処理）
    - POST /books/{id}/decommission（除籍処理）
    - エラーハンドリング
    - _Requirements: 1.1, 1.2, 2.1, 2.2, 2.3, 2.4, 5.1, 5.2, 6.1, 6.2_

  - [ ]* 10.2 BookControllerのユニットテスト
    - MockMvcを使用したコントローラーテスト
    - 各エンドポイントの正常系・異常系テスト
    - _Requirements: BookController関連要件_

- [ ] 11. コントローラー層の実装 - PatronController

  - [x] 11.1 PatronControllerの実装
    - GET /patrons（一覧・検索画面）
    - GET /patrons/new（登録画面）
    - POST /patrons（登録処理）
    - GET /patrons/{id}（詳細画面）
    - GET /patrons/{id}/edit（編集画面）
    - POST /patrons/{id}（更新処理）
    - POST /patrons/{id}/deactivate（無効化処理）
    - GET /patrons/{id}/loans（貸出状況画面）
    - エラーハンドリング
    - _Requirements: 9.1, 9.2, 10.1, 10.2, 10.3, 11.1, 11.2, 12.1, 12.2, 13.1_

  - [ ]* 11.2 PatronControllerのユニットテスト
    - MockMvcを使用したコントローラーテスト
    - 各エンドポイントの正常系・異常系テスト
    - _Requirements: PatronController関連要件_

- [ ] 12. コントローラー層の実装 - LoanController

  - [x] 12.1 LoanControllerの実装
    - GET /loans（貸出履歴画面）
    - GET /loans/active（貸出中一覧画面）
    - GET /loans/new（貸出処理画面）
    - POST /loans（貸出処理）
    - POST /loans/{id}/return（返却処理）
    - エラーハンドリング
    - _Requirements: 3.1, 3.2, 3.5, 4.1, 4.2, 4.5, 7.1, 7.2, 8.1_

  - [ ]* 12.2 LoanControllerのユニットテスト
    - MockMvcを使用したコントローラーテスト
    - 各エンドポイントの正常系・異常系テスト
    - _Requirements: LoanController関連要件_

- [ ] 13. コントローラー層の実装 - StatisticsController

  - [x] 13.1 StatisticsControllerの実装
    - GET /statistics（統計ダッシュボード画面）
    - エラーハンドリング
    - _Requirements: 14.1, 14.2, 14.3, 14.4_

  - [ ]* 13.2 StatisticsControllerのユニットテスト
    - MockMvcを使用したコントローラーテスト
    - _Requirements: StatisticsController関連要件_

- [ ] 14. コントローラー層の実装 - ConfigController

  - [x] 14.1 ConfigControllerの実装
    - GET /config（システム設定画面）
    - POST /config（システム設定更新処理）
    - エラーハンドリング
    - _Requirements: 15.1, 15.2, 15.3, 15.4_

  - [ ]* 14.2 ConfigControllerのユニットテスト
    - MockMvcを使用したコントローラーテスト
    - _Requirements: ConfigController関連要件_

- [ ] 15. Thymeleafテンプレートの実装 - 共通レイアウト

  - [x] 15.1 共通レイアウトとフラグメントの実装
    - layout.html（共通レイアウト）
    - fragments/header.html（ヘッダー）
    - fragments/nav.html（ナビゲーション）
    - fragments/footer.html（フッター）
    - fragments/pagination.html（ページネーション）
    - fragments/alert.html（通知・エラーメッセージ）
    - Bootstrap 5の統合
    - _Requirements: 全体_

- [ ] 16. Thymeleafテンプレートの実装 - 蔵書管理画面

  - [x] 16.1 蔵書管理画面の実装
    - books/list.html（一覧・検索画面）
    - books/form.html（登録・編集画面）
    - books/detail.html（詳細画面）
    - フォームバリデーション表示
    - エラーメッセージ表示
    - _Requirements: 1.1, 1.2, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 5.1, 5.2, 6.1, 6.2_

- [ ] 17. Thymeleafテンプレートの実装 - 利用者管理画面

  - [x] 17.1 利用者管理画面の実装
    - patrons/list.html（一覧・検索画面）
    - patrons/form.html（登録・編集画面）
    - patrons/detail.html（詳細画面）
    - patrons/loans.html（貸出状況画面）
    - フォームバリデーション表示
    - エラーメッセージ表示
    - _Requirements: 9.1, 9.2, 10.1, 10.2, 10.3, 11.1, 11.2, 12.1, 12.2, 13.1, 13.2, 13.3_

- [ ] 18. Thymeleafテンプレートの実装 - 貸出管理画面

  - [x] 18.1 貸出管理画面の実装
    - loans/form.html（貸出処理画面）
    - loans/active.html（貸出中一覧画面）
    - loans/history.html（貸出履歴画面）
    - 延滞表示の強調
    - エラーメッセージ表示
    - _Requirements: 3.1, 3.2, 3.5, 4.1, 4.2, 4.5, 7.1, 7.2, 7.3, 7.4, 8.1, 8.2, 8.3, 8.4_

- [ ] 19. Thymeleafテンプレートの実装 - 統計・設定画面

  - [x] 19.1 統計ダッシュボード画面の実装
    - statistics/dashboard.html（統計ダッシュボード）
    - 蔵書統計、利用者統計、貸出統計の表示
    - グラフ表示（オプション）
    - _Requirements: 14.1, 14.2, 14.3, 14.4_

  - [x] 19.2 システム設定画面の実装
    - config/form.html（システム設定画面）
    - フォームバリデーション表示
    - エラーメッセージ表示
    - _Requirements: 15.1, 15.2, 15.3, 15.4_

- [ ] 20. 静的リソースとスタイリング

  - [x] 20.1 CSSとJavaScriptの実装
    - カスタムCSSの作成（static/css/style.css）
    - JavaScriptの実装（フォームバリデーション、UI強化）
    - レスポンシブデザインの調整
    - _Requirements: 全体_

- [ ] 21. 初期データとデータベース設定

  - [x] 21.1 初期データの作成
    - data.sqlの作成（デフォルトシステム設定）
    - テストデータの作成（オプション）
    - _Requirements: 15.1, 15.3_

- [x] 22. 最終チェックポイント - 全テストの実行と統合確認
  - 全てのテストが通過することを確認
  - エンドツーエンドの動作確認
  - 問題があれば質問する

## 注記

- `*`マークが付いたタスクはオプションであり、コア機能の実装を優先する場合はスキップ可能です
- 各タスクは特定の要件を参照しており、トレーサビリティを確保しています
- チェックポイントタスクでは段階的な検証を行います
- プロパティテストは普遍的な正確性プロパティを検証します
- ユニットテストは特定の例とエッジケースを検証します
