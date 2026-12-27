# Архитектура приложения ForumApp

## 🏗 Общий обзор архитектуры

Приложение **ForumApp** использует классическую слоистую архитектуру (Layered Architecture) на основе шаблона **Repository**:

```mermaid
graph TD
    UI[UI Layer: Activities & Fragments] -->|Calls API| REPO[Repository Layer: ForumRepository]
    REPO -->|Async Task Execution| DB[Data Layer: ForumDatabaseHelper / SQLite]
    REPO -->|Session & Prefs| SESS[SessionManager / SharedPreferences]
    UI -->|Displays Data| MODELS[Domain Models: User, Post, Category, Comment]
    REPO -->|Returns Domain Objects| UI
```

---

## 🧩 Компоненты системы

### 1. Слой представления (UI Layer)
- **Activities**:
  - `MainActivity`: Основная активность с нижним меню навигации (`BottomNavigationView`) и контейнером для фрагментов.
  - `LoginActivity` & `RegisterActivity`: Экраны аутентификации и регистрации.
  - `AdminActivity`: Экран панели администратора (статистика и добавление категорий).
  - `PostDetailActivity`: Экран детального просмотра публикации, комментариев и добавления ответа.
- **Fragments**:
  - `HomeFragment`: Лента публикаций с фильтром категорий.
  - `SearchFragment`: Реалтайм-поиск публикаций.
  - `CreatePostFragment`: Форма создания публикации с загрузкой фото.
  - `NotificationsFragment`: Уведомления пользователя о комментариях к его постам.
  - `ProfileFragment`: Профиль пользователя, его посты и переключатель темы.

### 2. Слой репозитория и данных (Repository Layer)
- **`ForumRepository`**:
  - Центральный класс бизнес-логики.
  - Все операции с базой данных выполняются в фоновом потоке через `ExecutorService`.
  - Результаты возвращаются в главный UI-поток с помощью `Handler(Looper.getMainLooper())` через универсальный `DataCallback<T>`.

### 3. Слой базы данных (Database Layer)
- **`ForumDatabaseHelper`**:
  - Наследует `SQLiteOpenHelper`.
  - Настраивает внешние ключи (`setForeignKeyConstraintsEnabled(true)`).
  - Создает 5 таблиц и заполняет их первыми демонстрационными данными (`seedInitialData`).

---

## 🔒 Безопасность и Сессии

- **Хеширование паролей**: `SecurityUtils` хеширует пароли с помощью **SHA-256** и статичной соли.
- **Менеджер сессий**: `SessionManager` хранит ID текущего пользователя, роль, имя и режим темы в `SharedPreferences`.
