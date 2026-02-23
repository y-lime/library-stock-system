-- 図書館蔵書管理システム 初期データ

-- デフォルトシステム設定
-- Use MERGE for H2 compatibility (upsert)
MERGE INTO system_config (id, max_loan_limit, loan_period_days, updated_by)
KEY (id)
VALUES (1, 5, 14, 'system');

-- ============================================
-- テストデータ（オプション）
-- 開発・デモ・テスト用のサンプルデータ
-- 本番環境では以下のセクションをコメントアウトまたは削除してください
-- ============================================

-- テスト用蔵書データ
INSERT INTO books (id, isbn, title, author, publisher, publish_year, status, created_at, updated_at) VALUES
('11111111-1111-1111-1111-111111111111', '978-4-06-519981-0', 'ソフトウェアアーキテクチャの基礎', 'Mark Richards, Neal Ford', 'オライリー・ジャパン', 2022, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('22222222-2222-2222-2222-222222222222', '978-4-87311-933-2', 'リファクタリング 第2版', 'Martin Fowler', 'オーム社', 2019, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('33333333-3333-3333-3333-333333333333', '978-4-87311-933-2', 'リファクタリング 第2版', 'Martin Fowler', 'オーム社', 2019, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('44444444-4444-4444-4444-444444444444', '978-4-297-12891-0', 'プログラミングTypeScript', 'Boris Cherny', '技術評論社', 2020, 'LOANED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('55555555-5555-5555-5555-555555555555', '978-4-8144-0065-5', 'Clean Code', 'Robert C. Martin', 'アスキー・メディアワークス', 2009, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('66666666-6666-6666-6666-666666666666', '978-4-87311-774-1', 'デザインパターン', 'Erich Gamma', 'ソフトバンククリエイティブ', 2007, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('77777777-7777-7777-7777-777777777777', '978-4-87311-361-3', 'アジャイルソフトウェア開発の奥義', 'Robert C. Martin', 'ソフトバンククリエイティブ', 2008, 'LOANED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('88888888-8888-8888-8888-888888888888', '978-4-87311-361-3', 'アジャイルソフトウェア開発の奥義', 'Robert C. Martin', 'ソフトバンククリエイティブ', 2008, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('99999999-9999-9999-9999-999999999999', '978-4-87311-589-1', 'テスト駆動開発', 'Kent Beck', 'オーム社', 2017, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '978-4-87311-704-8', 'Effective Java 第3版', 'Joshua Bloch', '丸善出版', 2018, 'LOANED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '978-4-87311-704-8', 'Effective Java 第3版', 'Joshua Bloch', '丸善出版', 2018, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('dddddddd-dddd-dddd-dddd-dddddddddddd', '978-4-87311-888-5', 'プログラミング言語Go', 'Alan A. A. Donovan', '丸善出版', 2016, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', '978-4-87311-919-6', 'Pythonチュートリアル 第4版', 'Guido van Rossum', 'オライリー・ジャパン', 2020, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('ffffffff-ffff-ffff-ffff-ffffffffffff', '978-4-87311-845-8', 'データ指向アプリケーションデザイン', 'Martin Kleppmann', 'オライリー・ジャパン', 2019, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 除籍済み蔵書（別のINSERT文で追加）
INSERT INTO books (id, isbn, title, author, publisher, publish_year, status, created_at, updated_at, decommissioned_at, decommission_reason) VALUES
('cccccccc-cccc-cccc-cccc-cccccccccccc', '978-4-87311-704-8', 'Effective Java 第3版', 'Joshua Bloch', '丸善出版', 2018, 'DECOMMISSIONED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '破損のため除籍');

-- テスト用利用者データ
INSERT INTO patrons (id, name, contact, address, status, created_at, updated_at) VALUES
('10000000-0000-0000-0000-000000000001', '山田太郎', 'yamada@example.com', '東京都渋谷区1-2-3', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10000000-0000-0000-0000-000000000002', '佐藤花子', 'sato@example.com', '東京都新宿区4-5-6', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10000000-0000-0000-0000-000000000003', '鈴木一郎', 'suzuki@example.com', '神奈川県横浜市7-8-9', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10000000-0000-0000-0000-000000000004', '田中美咲', 'tanaka@example.com', '千葉県千葉市10-11-12', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 無効化済み利用者（別のINSERT文で追加）
INSERT INTO patrons (id, name, contact, address, status, created_at, updated_at, deactivated_at, deactivation_reason) VALUES
('10000000-0000-0000-0000-000000000005', '高橋健太', 'takahashi@example.com', '埼玉県さいたま市13-14-15', 'INACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '退会');

-- テスト用貸出記録データ
-- 現在貸出中の記録
INSERT INTO loans (id, book_id, patron_id, loan_date, due_date, return_date, overdue_days, status) VALUES
('20000000-0000-0000-0000-000000000001', '44444444-4444-4444-4444-444444444444', '10000000-0000-0000-0000-000000000001', CURRENT_DATE - 7, CURRENT_DATE + 7, NULL, NULL, 'ACTIVE'),
('20000000-0000-0000-0000-000000000002', '77777777-7777-7777-7777-777777777777', '10000000-0000-0000-0000-000000000002', CURRENT_DATE - 10, CURRENT_DATE + 4, NULL, NULL, 'ACTIVE'),
('20000000-0000-0000-0000-000000000003', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '10000000-0000-0000-0000-000000000003', CURRENT_DATE - 20, CURRENT_DATE - 6, NULL, NULL, 'ACTIVE');

-- 返却済みの記録
INSERT INTO loans (id, book_id, patron_id, loan_date, due_date, return_date, overdue_days, status) VALUES
('20000000-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', '10000000-0000-0000-0000-000000000001', CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 15, 0, 'RETURNED'),
('20000000-0000-0000-0000-000000000005', '22222222-2222-2222-2222-222222222222', '10000000-0000-0000-0000-000000000002', CURRENT_DATE - 25, CURRENT_DATE - 11, CURRENT_DATE - 10, 0, 'RETURNED'),
('20000000-0000-0000-0000-000000000006', '55555555-5555-5555-5555-555555555555', '10000000-0000-0000-0000-000000000003', CURRENT_DATE - 40, CURRENT_DATE - 26, CURRENT_DATE - 20, 0, 'RETURNED'),
('20000000-0000-0000-0000-000000000007', '99999999-9999-9999-9999-999999999999', '10000000-0000-0000-0000-000000000004', CURRENT_DATE - 35, CURRENT_DATE - 21, CURRENT_DATE - 18, 0, 'RETURNED'),
('20000000-0000-0000-0000-000000000008', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '10000000-0000-0000-0000-000000000001', CURRENT_DATE - 50, CURRENT_DATE - 36, CURRENT_DATE - 30, 0, 'RETURNED'),
('20000000-0000-0000-0000-000000000009', 'dddddddd-dddd-dddd-dddd-dddddddddddd', '10000000-0000-0000-0000-000000000002', CURRENT_DATE - 45, CURRENT_DATE - 31, CURRENT_DATE - 25, 0, 'RETURNED'),
('20000000-0000-0000-0000-00000000000a', 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', '10000000-0000-0000-0000-000000000003', CURRENT_DATE - 60, CURRENT_DATE - 46, CURRENT_DATE - 40, 0, 'RETURNED'),
('20000000-0000-0000-0000-00000000000b', 'ffffffff-ffff-ffff-ffff-ffffffffffff', '10000000-0000-0000-0000-000000000004', CURRENT_DATE - 55, CURRENT_DATE - 41, CURRENT_DATE - 35, 0, 'RETURNED');

-- 延滞返却の記録（延滞日数あり）
INSERT INTO loans (id, book_id, patron_id, loan_date, due_date, return_date, overdue_days, status) VALUES
('20000000-0000-0000-0000-00000000000c', '66666666-6666-6666-6666-666666666666', '10000000-0000-0000-0000-000000000002', CURRENT_DATE - 70, CURRENT_DATE - 56, CURRENT_DATE - 50, 6, 'RETURNED'),
('20000000-0000-0000-0000-00000000000d', '88888888-8888-8888-8888-888888888888', '10000000-0000-0000-0000-000000000003', CURRENT_DATE - 65, CURRENT_DATE - 51, CURRENT_DATE - 48, 3, 'RETURNED');
