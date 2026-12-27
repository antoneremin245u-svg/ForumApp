# ForumApp — Мобильное приложение форума для Android

**ForumApp** — это полнофункциональное клиентское приложение для общения в сообществе, созданное под Android на языке **Java** с использованием встроенной локальной базы данных **SQLite**. Приложение полностью автономно, имеет современный интерфейс на основе **Material Design 3**, поддерживает тёмную и светлую темы, ролевую модель пользователей и полный набор возможностей социальных форумов.

---

## 🌟 Основные возможности

- 🔑 **Аутентификация и профили**: Регистрация, авторизация, просмотр и редактирование профиля (аватар с автогенерацией инициалов, цвет аватара, имя, о себе).
- 📜 **Лента публикаций**: Просмотр постов с фильтрацией по категориям, отображением автора, времени публикации, количества лайков и комментариев.
- ➕ **Создание публикаций**: Возможность публикации текстовых постов с выбором категории и прикреплением изображений из галереи.
- 🔍 **Поиск постов**: Мгновенный поиск по заголовкам и содержимому публикаций в режиме реального времени.
- 💬 **Комментарии и Лайки**: Возможность оставлять комментарии к публикациям и ставить/снимать лайки.
- 🔔 **Уведомления**: Просмотр комментариев других пользователей, оставленных к вашим публикациям.
- 👑 **Панель администратора**: Просмотр общей статистики (пользователи, посты, комментарии, категории) и создание новых категорий.
- 🌓 **Тёмная тема**: Поддержка тёмного и светлого режимов с сохранением предпочтений пользователя.

---

## 🛠 Технологический стек

- **Язык программирования**: Java 17
- **Платформа**: Android SDK (Min SDK 24, Target SDK 34)
- **UI & Архитектура**: 
  - AndroidX AppCompat & Material Components (Material 3)
  - Activity & Fragments с BottomNavigationView
  - Pattern **Repository** для разделения бизнес-логики и работы с БД
  - `ExecutorService` и `Handler(Looper.getMainLooper())` для асинхронных операций
- **База данных**:
  - **SQLite** (`SQLiteOpenHelper`)
  - Поддержка внешних ключей (`FOREIGN KEY`) и каскадного удаления (`ON DELETE CASCADE`)
  - Использованием транзакций и проверок уникальности (`UNIQUE`)
- **Сессии и Настройки**: `SharedPreferences` (`SessionManager`)
- **Безопасность**: Хеширование паролей алгоритмом SHA-256 с солью (`SecurityUtils`)

---

## 🔑 Учётные данные по умолчанию (Demo Accounts)

При первом запуске база данных автоматически заполняется начальными демонстрационными данными:

| Роль | Логин | Пароль | Описание |
| :--- | :--- | :--- | :--- |
| **Администратор** | `admin` | `admin123` | Права модератора, доступ к панели администратора и удалению любого контента |
| **Пользователь** | `alex` | `123456` | Обычный участник сообщества |

---

## 📁 Структура проекта

```text
ForumApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/forumapp/
│   │   │   ├── activities/        # MainActivity, LoginActivity, RegisterActivity, AdminActivity, PostDetailActivity
│   │   │   ├── adapters/          # PostAdapter, CommentAdapter (RecyclerView)
│   │   │   ├── database/          # ForumDatabaseHelper (SQLite DDL & seeding)
│   │   │   ├── fragments/         # HomeFragment, SearchFragment, CreatePostFragment, NotificationsFragment, ProfileFragment
│   │   │   ├── models/            # User, Post, Category, Comment
│   │   │   ├── repository/        # ForumRepository (Async DAO / CRUD)
│   │   │   └── utils/             # FormatUtils, SecurityUtils, SessionManager
│   │   └── res/                   # Layouts, drawables, values, colors, themes
│   └── build.gradle.kts
├── doc/                           # Архитектурная документация и схема БД
│   ├── architecture.md
│   └── database_schema.md
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚀 Сборка и запуск

### Требования
- Android Studio Jellyfish (или новее) / IntelliJ IDEA
- JDK 17
- Android SDK 34 (или выше)

### Инструкция по сборке

1. Клонируйте репозиторий:
   ```bash
   git clone https://github.com/USERNAME/ForumApp.git
   cd ForumApp
   ```

2. Соберите Debug APK с помощью Gradle Wrapper:
   - **Windows**:
     ```powershell
     .\gradlew.bat assembleDebug
     ```
   - **Linux / macOS**:
     ```bash
     ./gradlew assembleDebug
     ```

3. Исполняемый файл `.apk` будет создан по адресу:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 📄 Лицензия

Проект распространяется под лицензией MIT.
