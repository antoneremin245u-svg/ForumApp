package com.example.forumapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.forumapp.utils.SecurityUtils;

public class ForumDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "forum_app.db";
    public static final int DATABASE_VERSION = 1;

    // Таблица 1: Users
    public static final String TABLE_USERS = "Users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_DISPLAY_NAME = "display_name";
    public static final String COL_USER_PASSWORD_HASH = "password_hash";
    public static final String COL_USER_BIO = "bio";
    public static final String COL_USER_AVATAR_COLOR = "avatar_color";
    public static final String COL_USER_ROLE = "role";
    public static final String COL_USER_CREATED_AT = "created_at";

    // Таблица 2: Categories
    public static final String TABLE_CATEGORIES = "Categories";
    public static final String COL_CAT_ID = "id";
    public static final String COL_CAT_NAME = "name";
    public static final String COL_CAT_DESCRIPTION = "description";
    public static final String COL_CAT_COLOR = "color";

    // Таблица 3: Posts
    public static final String TABLE_POSTS = "Posts";
    public static final String COL_POST_ID = "id";
    public static final String COL_POST_USER_ID = "user_id";
    public static final String COL_POST_CATEGORY_ID = "category_id";
    public static final String COL_POST_TITLE = "title";
    public static final String COL_POST_CONTENT = "content";
    public static final String COL_POST_IMAGE_URI = "image_uri";
    public static final String COL_POST_CREATED_AT = "created_at";

    // Таблица 4: Comments
    public static final String TABLE_COMMENTS = "Comments";
    public static final String COL_COMMENT_ID = "id";
    public static final String COL_COMMENT_POST_ID = "post_id";
    public static final String COL_COMMENT_USER_ID = "user_id";
    public static final String COL_COMMENT_TEXT = "text";
    public static final String COL_COMMENT_CREATED_AT = "created_at";

    // Таблица 5: Likes
    public static final String TABLE_LIKES = "Likes";
    public static final String COL_LIKE_ID = "id";
    public static final String COL_LIKE_POST_ID = "post_id";
    public static final String COL_LIKE_USER_ID = "user_id";
    public static final String COL_LIKE_CREATED_AT = "created_at";

    private static ForumDatabaseHelper instance;

    public static synchronized ForumDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ForumDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private ForumDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Обязательное включение поддержки внешних ключей FOREIGN KEY в SQLite
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Создание таблицы Users
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                COL_USER_DISPLAY_NAME + " TEXT NOT NULL, " +
                COL_USER_PASSWORD_HASH + " TEXT NOT NULL, " +
                COL_USER_BIO + " TEXT, " +
                COL_USER_AVATAR_COLOR + " INTEGER NOT NULL, " +
                COL_USER_ROLE + " TEXT NOT NULL DEFAULT 'user', " +
                COL_USER_CREATED_AT + " INTEGER NOT NULL" +
                ");";

        // 2. Создание таблицы Categories
        String createCategoriesTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_NAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                COL_CAT_DESCRIPTION + " TEXT, " +
                COL_CAT_COLOR + " INTEGER NOT NULL" +
                ");";

        // 3. Создание таблицы Posts
        String createPostsTable = "CREATE TABLE " + TABLE_POSTS + " (" +
                COL_POST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_POST_USER_ID + " INTEGER NOT NULL, " +
                COL_POST_CATEGORY_ID + " INTEGER NOT NULL, " +
                COL_POST_TITLE + " TEXT NOT NULL, " +
                COL_POST_CONTENT + " TEXT NOT NULL, " +
                COL_POST_IMAGE_URI + " TEXT, " +
                COL_POST_CREATED_AT + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_POST_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_POST_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COL_CAT_ID + ") ON DELETE CASCADE" +
                ");";

        // 4. Создание таблицы Comments
        String createCommentsTable = "CREATE TABLE " + TABLE_COMMENTS + " (" +
                COL_COMMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_COMMENT_POST_ID + " INTEGER NOT NULL, " +
                COL_COMMENT_USER_ID + " INTEGER NOT NULL, " +
                COL_COMMENT_TEXT + " TEXT NOT NULL, " +
                COL_COMMENT_CREATED_AT + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_COMMENT_POST_ID + ") REFERENCES " + TABLE_POSTS + "(" + COL_POST_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_COMMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE" +
                ");";

        // 5. Создание таблицы Likes (с защитой от повторного лайка от одного пользователя)
        String createLikesTable = "CREATE TABLE " + TABLE_LIKES + " (" +
                COL_LIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LIKE_POST_ID + " INTEGER NOT NULL, " +
                COL_LIKE_USER_ID + " INTEGER NOT NULL, " +
                COL_LIKE_CREATED_AT + " INTEGER NOT NULL, " +
                "UNIQUE(" + COL_LIKE_POST_ID + ", " + COL_LIKE_USER_ID + "), " +
                "FOREIGN KEY(" + COL_LIKE_POST_ID + ") REFERENCES " + TABLE_POSTS + "(" + COL_POST_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_LIKE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE" +
                ");";

        db.execSQL(createUsersTable);
        db.execSQL(createCategoriesTable);
        db.execSQL(createPostsTable);
        db.execSQL(createCommentsTable);
        db.execSQL(createLikesTable);

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POSTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long now = System.currentTimeMillis();

        // 1. Администратор по умолчанию: логин admin, пароль admin123
        ContentValues adminValues = new ContentValues();
        adminValues.put(COL_USER_USERNAME, "admin");
        adminValues.put(COL_USER_DISPLAY_NAME, "Администратор");
        adminValues.put(COL_USER_PASSWORD_HASH, SecurityUtils.hashPassword("admin123"));
        adminValues.put(COL_USER_BIO, "Главный модератор и администратор сообщества «Форум».");
        adminValues.put(COL_USER_AVATAR_COLOR, 0xFF4F46E5);
        adminValues.put(COL_USER_ROLE, "admin");
        adminValues.put(COL_USER_CREATED_AT, now - 86_400_000L * 5);
        long adminId = db.insert(TABLE_USERS, null, adminValues);

        // 2. Тестовый пользователь: логин alex, пароль 123456
        ContentValues userValues = new ContentValues();
        userValues.put(COL_USER_USERNAME, "alex");
        userValues.put(COL_USER_DISPLAY_NAME, "Алексей Смирнов");
        userValues.put(COL_USER_PASSWORD_HASH, SecurityUtils.hashPassword("123456"));
        userValues.put(COL_USER_BIO, "Изучаю мобильную разработку под Android и делюсь опытом.");
        userValues.put(COL_USER_AVATAR_COLOR, 0xFF10B981);
        userValues.put(COL_USER_ROLE, "user");
        userValues.put(COL_USER_CREATED_AT, now - 86_400_000L * 3);
        long userId = db.insert(TABLE_USERS, null, userValues);

        // 3. Категории
        long catGeneral = insertCategory(db, "Общее", "Свободное общение и знакомство участников", 0xFF4F46E5);
        long catDev = insertCategory(db, "Разработка", "Программирование, Android, базы данных и архитектура", 0xFF0EA5E9);
        long catQuestions = insertCategory(db, "Вопросы и помощь", "Помощь новичкам и разбор сложных задач", 0xFFF59E0B);
        long catNews = insertCategory(db, "Новости IT", "Свежие тренды технологий и мобильных платформ", 0xFF10B981);

        // 4. Демонстрационные публикации
        long post1 = insertPost(db, adminId, catGeneral,
                "Добро пожаловать на наш новый Форум!",
                "Приветствуем всех участников сообщества! Здесь вы можете создавать публикации, задавать вопросы по программированию, делиться идеями, ставить лайки и обсуждать темы в комментариях.\n\nПожалуйста, соблюдайте взаимное уважение и выбирайте подходящую категорию при создании поста.",
                now - 7_200_000L);

        long post2 = insertPost(db, userId, catDev,
                "Почему SQLite идеально подходит для локальных Android-приложений",
                "Встроенная реляционная база данных SQLite не требует отдельного сервера, поддерживает внешние ключи (FOREIGN KEY), транзакции и быструю выборку данных. В связке с паттерном Repository и фоновыми потоками интерфейс работает плавно и без зависаний.",
                now - 3_600_000L);

        long post3 = insertPost(db, userId, catQuestions,
                "Какие темы оформления вам нравятся больше: светлая или тёмная?",
                "В приложении поддерживаются обе темы оформления. Напишите в комментариях, какой режим вы используете чаще всего днём и вечером!",
                now - 900_000L);

        // 5. Демонстрационные комментарии и лайки
        insertComment(db, post1, userId, "Спасибо за отличную площадку! Интерфейс очень удобный и быстрый.", now - 5_400_000L);
        insertComment(db, post2, adminId, "Полностью согласен! Грамотная архитектура с разделением слоёв экономит кучу времени при поддержке проекта.", now - 1_800_000L);

        insertLike(db, post1, userId, now - 5_400_000L);
        insertLike(db, post2, adminId, now - 1_800_000L);
        insertLike(db, post2, userId, now - 1_700_000L);
    }

    private long insertCategory(SQLiteDatabase db, String name, String desc, int color) {
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_NAME, name);
        cv.put(COL_CAT_DESCRIPTION, desc);
        cv.put(COL_CAT_COLOR, color);
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    private long insertPost(SQLiteDatabase db, long userId, long catId, String title, String content, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put(COL_POST_USER_ID, userId);
        cv.put(COL_POST_CATEGORY_ID, catId);
        cv.put(COL_POST_TITLE, title);
        cv.put(COL_POST_CONTENT, content);
        cv.put(COL_POST_CREATED_AT, createdAt);
        return db.insert(TABLE_POSTS, null, cv);
    }

    private void insertComment(SQLiteDatabase db, long postId, long userId, String text, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put(COL_COMMENT_POST_ID, postId);
        cv.put(COL_COMMENT_USER_ID, userId);
        cv.put(COL_COMMENT_TEXT, text);
        cv.put(COL_COMMENT_CREATED_AT, createdAt);
        db.insert(TABLE_COMMENTS, null, cv);
    }

    private void insertLike(SQLiteDatabase db, long postId, long userId, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put(COL_LIKE_POST_ID, postId);
        cv.put(COL_LIKE_USER_ID, userId);
        cv.put(COL_LIKE_CREATED_AT, createdAt);
        db.insert(TABLE_LIKES, null, cv);
    }
}