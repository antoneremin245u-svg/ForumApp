# Схема базы данных ForumApp

База данных SQLite приложения **ForumApp** (`forum_app.db`) состоит из 5 связанных реляционных таблиц.

---

## 📊 ER-Диаграмма

```mermaid
erDiagram
    Users ||--o{ Posts : "создаёт"
    Users ||--o{ Comments : "пишет"
    Users ||--o{ Likes : "ставит"
    Categories ||--o{ Posts : "содержит"
    Posts ||--o{ Comments : "содержит"
    Posts ||--o{ Likes : "получает"

    Users {
        INTEGER id PK
        TEXT username UK
        TEXT display_name
        TEXT password_hash
        TEXT bio
        INTEGER avatar_color
        TEXT role
        INTEGER created_at
    }

    Categories {
        INTEGER id PK
        TEXT name UK
        TEXT description
        INTEGER color
    }

    Posts {
        INTEGER id PK
        INTEGER user_id FK
        INTEGER category_id FK
        TEXT title
        TEXT content
        TEXT image_uri
        INTEGER created_at
    }

    Comments {
        INTEGER id PK
        INTEGER post_id FK
        INTEGER user_id FK
        TEXT text
        INTEGER created_at
    }

    Likes {
        INTEGER id PK
        INTEGER post_id FK
        INTEGER user_id FK
        INTEGER created_at
    }
```

---

## 📋 Описание таблиц

### 1. Таблица `Users`
Хранит данные пользователей системы.

| Поле | Тип | Ограничения | Описание |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Уникальный идентификатор |
| `username` | TEXT | NOT NULL UNIQUE COLLATE NOCASE | Логин пользователя |
| `display_name` | TEXT | NOT NULL | Отображаемое имя |
| `password_hash` | TEXT | NOT NULL | Хеш пароля SHA-256 |
| `bio` | TEXT | | Описание «О себе» |
| `avatar_color` | INTEGER | NOT NULL | Цвет фона аватара (ARGB) |
| `role` | TEXT | NOT NULL DEFAULT 'user' | Роль ('user' или 'admin') |
| `created_at` | INTEGER | NOT NULL | Время регистрации (timestamp) |

---

### 2. Таблица `Categories`
Категории публикаций.

| Поле | Тип | Ограничения | Описание |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Уникальный ID категории |
| `name` | TEXT | NOT NULL UNIQUE COLLATE NOCASE | Название категории |
| `description` | TEXT | | Краткое описание |
| `color` | INTEGER | NOT NULL | Цвет значка категории (ARGB) |

---

### 3. Таблица `Posts`
Публикации участников.

| Поле | Тип | Ограничения | Описание |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Уникальный ID поста |
| `user_id` | INTEGER | NOT NULL, FK(Users.id) ON DELETE CASCADE | Автор публикации |
| `category_id` | INTEGER | NOT NULL, FK(Categories.id) ON DELETE CASCADE | Категория |
| `title` | TEXT | NOT NULL | Заголовок публикации |
| `content` | TEXT | NOT NULL | Содержимое поста |
| `image_uri` | TEXT | | URI прикрепеленного фото |
| `created_at` | INTEGER | NOT NULL | Время создания |

---

### 4. Таблица `Comments`
Комментарии к публикациям.

| Поле | Тип | Ограничения | Описание |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Уникальный ID комментария |
| `post_id` | INTEGER | NOT NULL, FK(Posts.id) ON DELETE CASCADE | Публикация |
| `user_id` | INTEGER | NOT NULL, FK(Users.id) ON DELETE CASCADE | Автор комментария |
| `text` | TEXT | NOT NULL | Текст комментария |
| `created_at` | INTEGER | NOT NULL | Время создания |

---

### 5. Таблица `Likes`
Лайки к публикациям.

| Поле | Тип | Ограничения | Описание |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Уникальный ID лайка |
| `post_id` | INTEGER | NOT NULL, FK(Posts.id) ON DELETE CASCADE | Публикация |
| `user_id` | INTEGER | NOT NULL, FK(Users.id) ON DELETE CASCADE | Пользователь |
| `created_at` | INTEGER | NOT NULL | Время создания |

> **Примечание:** Ограничение `UNIQUE(post_id, user_id)` предотвращает повторные лайки от одного и того же пользователя.
