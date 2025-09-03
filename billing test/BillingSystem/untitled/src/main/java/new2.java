/*

CREATE DATABASE BillingSystem;
GO

USE BillingSystem;
GO

CREATE TABLE users (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    full_name NVARCHAR(100) NOT NULL,
    email NVARCHAR(255) NOT NULL UNIQUE,
    password_hash NVARCHAR(255) NOT NULL,
    phone_number CHAR(9) NOT NULL,
    phone_country_code VARCHAR(6) NOT NULL,
    id_type VARCHAR(20) CHECK (id_type IN ('national_id', 'passport')),
    id_number CHAR(10) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE()
);

CREATE TABLE billers (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    biller_name NVARCHAR(100) NOT NULL,
    type VARCHAR(50) CHECK (type IN ('electricity', 'water', 'university')),
    country NVARCHAR(50) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE()
);


CREATE TABLE services (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    biller_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES billers(id),
    service_name NVARCHAR(100) NOT NULL,
    description NVARCHAR(255),
    is_active BIT DEFAULT 1
);


CREATE TABLE bills (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    user_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES users(id),
    biller_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES billers(id),
    service_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES services(id),
    account_reference NVARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(10) CHECK (status IN ('unpaid', 'paid', 'overdue')) DEFAULT 'unpaid',
    created_at DATETIME2 DEFAULT GETDATE()
);


CREATE TABLE payments (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    user_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES users(id),
    bill_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES bills(id),
    payment_method VARCHAR(20) CHECK (payment_method IN ('visa', 'mastercard', 'fake-bank')),
    card_last_digits CHAR(4),
    paid_at DATETIME2 DEFAULT GETDATE(),
    status VARCHAR(10) CHECK (status IN ('success', 'failed'))
);


CREATE TABLE otp_codes (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    user_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES users(id),
    code CHAR(6) NOT NULL,
    expires_at DATETIME2 NOT NULL,
    is_used BIT DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE()
);

CREATE TABLE bank_accounts (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    user_id UNIQUEIDENTIFIER NOT NULL FOREIGN KEY REFERENCES users(id),
    bank_name NVARCHAR(100) NOT NULL,
    account_number NVARCHAR(20) NOT NULL,
    balance DECIMAL(12,2) DEFAULT 0,
    card_number NVARCHAR(20),
    card_expiry CHAR(5),  -- MM/YY
    cvv CHAR(3),
    created_at DATETIME2 DEFAULT GETDATE()
);

INSERT INTO users (full_name, email, password_hash, phone_number, phone_country_code, id_type, id_number)
VALUES
('Mohammad Hasan', 'ahmad@gmail.com', 'hashed_password_here', '791234567', '+962', 'national_id', '1234567890');


*/


