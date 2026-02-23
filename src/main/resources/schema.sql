-- 図書館蔵書管理システム データベーススキーマ
-- PostgreSQL用DDL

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
