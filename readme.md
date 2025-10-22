# 🔐 Authentication Service - Task Management System

Authentication Service ini adalah bagian dari **Task Management Microservices**.  
Service ini bertanggung jawab terhadap proses **registrasi, autentikasi, manajemen user**, dan **pengelolaan token JWT
**.

---

## 📦 Fitur yang Tersedia

### 🔑 Auth API (`/api/v1/auth`)

| Endpoint        | Method | Deskripsi                    | Auth |
|-----------------|--------|------------------------------|------|
| `/signup`       | POST   | Registrasi user baru         | ❌    |
| `/authenticate` | POST   | Login dan generate JWT token | ❌    |

---

### 👤 User API (`/api/v1/user`)

| Endpoint                                | Method | Deskripsi                                              | Auth |
|-----------------------------------------|--------|--------------------------------------------------------|------|
| `/update`                               | PUT    | Update data user                                       | ✅    |
| `/{username}`                           | GET    | Ambil data user berdasarkan username                   | ✅    |
| `/`                                     | POST   | Ambil semua user (dengan optional filter/bulk request) | ✅    |
| `/confirmation-token/{username}`        | GET    | Dapatkan token konfirmasi untuk reset password         | ✅    |
| `/update-password/{confirmation-token}` | PUT    | Update password menggunakan token konfirmasi           | ✅    |

---

## 🔐 JWT Authentication

Semua endpoint di `/api/v1/user` membutuhkan autentikasi Bearer Token (kecuali `/auth`).  
Tambahkan header:

```http
Authorization: Bearer <your_token>
```

## 🛠️ Database Schema

### 📄 Table: `m_roles`

```sql
CREATE TABLE m_roles
(
	id         BIGSERIAL PRIMARY KEY,
	role_name  VARCHAR(50) UNIQUE NOT NULL,
	created_by VARCHAR(30),
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	updated_by VARCHAR(30),
	updated_at TIMESTAMP WITH TIME ZONE
);
```

### 📄 Table: `users`

```sql
CREATE TABLE users
(
	id                 BIGSERIAL PRIMARY KEY,
	username           VARCHAR(30) UNIQUE NOT NULL,
	full_name          VARCHAR(50)        NOT NULL,
	address            VARCHAR(150)       NOT NULL,
	dob                DATE               NOT NULL,
	role_id            BIGINT             NOT NULL,
	password_hash      VARCHAR(255)       NOT NULL,
	confirmation_token TEXT               NOT NULL,
	login_attempt      INT                NOT NULL DEFAULT 0,
	locked_account     BOOLEAN            NOT NULL DEFAULT false,
	created_by         VARCHAR(30),
	created_at         TIMESTAMP WITH TIME ZONE    DEFAULT CURRENT_TIMESTAMP,
	updated_by         VARCHAR(30),
	updated_at         TIMESTAMP WITH TIME ZONE,

	CONSTRAINT fk_user_role
		FOREIGN KEY (role_id)
			REFERENCES m_roles (id)
);
```