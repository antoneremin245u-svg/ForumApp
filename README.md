# ForumApp

Клиентское Android-приложение форума на Java 17 с локальной базой SQLite. Работает без бэкенда, поддерживает светлую и тёмную темы, роли пользователей, ленту с фильтрацией, поиск, комментарии, лайки и админку.

## Что умеет

- Вход, регистрация, редактирование профиля (имя, описание, цвет и инициалы аватара)
- Лента постов с фильтрацией по категориям, счётчиками лайков и комментариев
- Создание постов (текст, категория, картинка из галереи)
- Поиск по заголовкам и тексту
- Комментарии и лайки
- Уведомления о новых комментариях к своим постам
- Админ-панель: статистика и добавление категорий
- Переключение светлой и тёмной темы с сохранением выбора

## Стек и устройство

- Java 17, Android SDK (minSdk 24, targetSdk 34)
- UI: AppCompat, Material Components, Activity + Fragments + `BottomNavigationView`
- Слой данных: `ForumRepository`, фоновые задачи через `ExecutorService` и `Handler(Looper.getMainLooper())`
- БД: SQLite (`SQLiteOpenHelper`), внешние ключи с `ON DELETE CASCADE`, транзакции, `UNIQUE`
- Сессия: `SharedPreferences` (`SessionManager`)
- Пароли: SHA-256 с солью (`SecurityUtils`)

## Тестовые аккаунты

При первом запуске база заполняется демо-данными:

| Роль | Логин | Пароль | Доступ |
| :--- | :--- | :--- | :--- |
| Админ | `admin` | `admin123` | Модерация, удаление любого контента, админ-панель |
| Пользователь | `alex` | `123456` | Обычный аккаунт |

## Структура

```text
ForumApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/forumapp/
│   │   │   ├── activities/        # MainActivity, LoginActivity, RegisterActivity, AdminActivity, PostDetailActivity
│   │   │   ├── adapters/          # PostAdapter, CommentAdapter
│   │   │   ├── database/          # ForumDatabaseHelper
│   │   │   ├── fragments/         # HomeFragment, SearchFragment, CreatePostFragment, NotificationsFragment, ProfileFragment
│   │   │   ├── models/            # User, Post, Category, Comment
│   │   │   ├── repository/        # ForumRepository
│   │   │   └── utils/             # FormatUtils, SecurityUtils, SessionManager
│   │   └── res/
│   └── build.gradle.kts
├── doc/
│   ├── architecture.md
│   └── database_schema.md
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
