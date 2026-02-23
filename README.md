# 図書館蔵書管理システム (Library Management System)

図書館員が蔵書と利用者を効率的に管理するためのシステムです。

## 技術スタック

- **Java**: 17
- **Spring Boot**: 3.2.0
- **MyBatis**: 3.0.3
- **PostgreSQL**: 14+
- **Thymeleaf**: テンプレートエンジン
- **Maven**: ビルドツール
- **jqwik**: プロパティベーステスト
- **JUnit 5**: ユニットテスト

## 前提条件

- Java 17以上
- Maven 3.6以上
- PostgreSQL 14以上

## データベースセットアップ

1. PostgreSQLをインストール
2. データベースを作成:
```sql
CREATE DATABASE library_management;
```

3. `application.properties`でデータベース接続情報を設定

## プロジェクト構造

```
library-management/
├── src/
│   ├── main/
│   │   ├── java/com/library/management/
│   │   │   ├── LibraryManagementApplication.java
│   │   │   ├── model/           # ドメインモデル
│   │   │   ├── mapper/          # MyBatis Mapper
│   │   │   ├── service/         # サービス層
│   │   │   ├── controller/      # コントローラー
│   │   │   ├── dto/             # データ転送オブジェクト
│   │   │   ├── exception/       # カスタム例外
│   │   │   └── util/            # ユーティリティ
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       ├── data.sql
│   │       ├── mybatis/
│   │       │   ├── mybatis-config.xml
│   │       │   └── mapper/      # XMLマッピングファイル
│   │       ├── templates/       # Thymeleafテンプレート
│   │       └── static/          # 静的リソース
│   └── test/
│       ├── java/com/library/management/
│       │   ├── service/         # サービステスト
│       │   ├── mapper/          # Mapperテスト
│       │   ├── controller/      # コントローラーテスト
│       │   └── property/        # プロパティベーステスト
│       └── resources/
│           ├── application-test.properties
│           └── test-data.sql
└── pom.xml
```

## ビルドと実行

### ビルド
```bash
mvn clean install
```

### 実行
```bash
mvn spring-boot:run
```

アプリケーションは http://localhost:8080 で起動します。

## テスト実行

### 全テスト実行
```bash
mvn test
```

### プロパティベーステストのみ実行
```bash
mvn test -Dtest="*Property*"
```

## 開発状況

現在、プロジェクト構造とコア設定のセットアップが完了しました。
次のタスクでデータベーススキーマとモデルの実装を行います。

## ライセンス

このプロジェクトは教育目的で作成されています。
