# 📁 Project Service - Task Management System

Bagian dari **Task Management Microservices**.  
`Project Service` bertanggung jawab atas pengelolaan proyek dan keanggotaannya, termasuk perhitungan progres dan
filtering berdasarkan user login.

---

## 📦 Fitur yang Tersedia

| Endpoint                          | Method | Deskripsi                                       | Auth Required |
|-----------------------------------|--------|-------------------------------------------------|---------------|
| `/api/v1/project/create`          | POST   | Membuat proyek baru                             | ✅             |
| `/api/v1/project/{id}`            | PUT    | Memperbarui data proyek berdasarkan ID          | ✅             |
| `/api/v1/project/{id}`            | DELETE | Menghapus proyek (soft delete) berdasarkan ID   | ✅             |
| `/api/v1/project/{id}`            | GET    | Mengambil detail proyek berdasarkan ID          | ✅             |
| `/api/v1/project`                 | POST   | Mengambil semua proyek (dengan filter spesifik) | ✅             |
| `/api/v1/project/update-progress` | PUT    | Mengupdate progress proyek berdasarkan task     | ✅             |

---

## 🔐 Autentikasi

Semua endpoint menggunakan JWT Bearer Token.  
Tambahkan header berikut ke setiap request:

```http
Authorization: Bearer <your_token>
