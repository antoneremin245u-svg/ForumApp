package com.example.forumapp.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.example.forumapp.database.ForumDatabaseHelper;
import com.example.forumapp.models.Category;
import com.example.forumapp.models.Comment;
import com.example.forumapp.models.Post;
import com.example.forumapp.models.User;
import com.example.forumapp.utils.FormatUtils;
import com.example.forumapp.utils.SecurityUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ForumRepository {

    public interface DataCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    public static class ForumStats {
        public long usersCount;
        public long postsCount;
        public long commentsCount;
        public long categoriesCount;

        public ForumStats(long usersCount, long postsCount, long commentsCount, long categoriesCount) {
            this.usersCount = usersCount;
            this.postsCount = postsCount;
            this.commentsCount = commentsCount;
            this.categoriesCount = categoriesCount;
        }
    }

    private final ForumDatabaseHelper dbHelper;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public ForumRepository(Context context) {
        this.dbHelper = ForumDatabaseHelper.getInstance(context);
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void loginUser(String username, String password, DataCallback<User> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_USERS,
                    null,
                    ForumDatabaseHelper.COL_USER_USERNAME + " = ?",
                    new String[]{username},
                    null, null, null
            );
            User user = null;
            if (cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_PASSWORD_HASH));
                if (SecurityUtils.verifyPassword(password, storedHash)) {
                    user = cursorToUser(cursor);
                }
            }
            cursor.close();

            final User result = user;
            mainHandler.post(() -> {
                if (result != null) {
                    callback.onSuccess(result);
                } else {
                    callback.onError("Неверный логин или пароль");
                }
            });
        });
    }

    public void registerUser(String username, String displayName, String password, DataCallback<User> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_USERS,
                    null,
                    ForumDatabaseHelper.COL_USER_USERNAME + " = ?",
                    new String[]{username},
                    null, null, null
            );
            boolean exists = cursor.getCount() > 0;
            cursor.close();

            if (exists) {
                mainHandler.post(() -> callback.onError("Пользователь с таким логином уже существует"));
                return;
            }

            long now = System.currentTimeMillis();
            ContentValues cv = new ContentValues();
            cv.put(ForumDatabaseHelper.COL_USER_USERNAME, username);
            cv.put(ForumDatabaseHelper.COL_USER_DISPLAY_NAME, displayName);
            cv.put(ForumDatabaseHelper.COL_USER_PASSWORD_HASH, SecurityUtils.hashPassword(password));
            cv.put(ForumDatabaseHelper.COL_USER_BIO, "");
            cv.put(ForumDatabaseHelper.COL_USER_AVATAR_COLOR, FormatUtils.getRandomAvatarColor());
            cv.put(ForumDatabaseHelper.COL_USER_ROLE, "user");
            cv.put(ForumDatabaseHelper.COL_USER_CREATED_AT, now);

            long id = db.insert(ForumDatabaseHelper.TABLE_USERS, null, cv);
            if (id == -1) {
                mainHandler.post(() -> callback.onError("Ошибка при регистрации пользователя"));
            } else {
                User newUser = new User(id, username, displayName, cv.getAsString(ForumDatabaseHelper.COL_USER_PASSWORD_HASH), "", cv.getAsInteger(ForumDatabaseHelper.COL_USER_AVATAR_COLOR), "user", now);
                mainHandler.post(() -> callback.onSuccess(newUser));
            }
        });
    }

    public void getUserById(long userId, DataCallback<User> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_USERS,
                    null,
                    ForumDatabaseHelper.COL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)},
                    null, null, null
            );
            User user = null;
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();

            final User result = user;
            mainHandler.post(() -> {
                if (result != null) {
                    callback.onSuccess(result);
                } else {
                    callback.onError("Пользователь не найден");
                }
            });
        });
    }

    public void updateUserProfile(long userId, String displayName, String bio, int avatarColor, DataCallback<User> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(ForumDatabaseHelper.COL_USER_DISPLAY_NAME, displayName);
            cv.put(ForumDatabaseHelper.COL_USER_BIO, bio);
            cv.put(ForumDatabaseHelper.COL_USER_AVATAR_COLOR, avatarColor);

            db.update(
                    ForumDatabaseHelper.TABLE_USERS,
                    cv,
                    ForumDatabaseHelper.COL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );

            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_USERS,
                    null,
                    ForumDatabaseHelper.COL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)},
                    null, null, null
            );
            User user = null;
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();

            final User result = user;
            mainHandler.post(() -> {
                if (result != null) {
                    callback.onSuccess(result);
                } else {
                    callback.onError("Ошибка при обновлении профиля");
                }
            });
        });
    }

    public void getAllCategories(DataCallback<List<Category>> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_CATEGORIES,
                    null, null, null, null, null,
                    ForumDatabaseHelper.COL_CAT_ID + " ASC"
            );
            List<Category> list = new ArrayList<>();
            while (cursor.moveToNext()) {
                list.add(cursorToCategory(cursor));
            }
            cursor.close();
            mainHandler.post(() -> callback.onSuccess(list));
        });
    }

    public void addCategory(String name, String desc, int color, DataCallback<Boolean> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(ForumDatabaseHelper.COL_CAT_NAME, name);
            cv.put(ForumDatabaseHelper.COL_CAT_DESCRIPTION, desc);
            cv.put(ForumDatabaseHelper.COL_CAT_COLOR, color);

            long id = db.insert(ForumDatabaseHelper.TABLE_CATEGORIES, null, cv);
            mainHandler.post(() -> {
                if (id != -1) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Категория с таким названием уже существует");
                }
            });
        });
    }

    public void getPosts(long categoryId, String searchQuery, long userIdFilter, long currentUserId, DataCallback<List<Post>> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            StringBuilder sql = new StringBuilder();
            sql.append("SELECT p.*, ")
                    .append("u.").append(ForumDatabaseHelper.COL_USER_DISPLAY_NAME).append(" AS author_name, ")
                    .append("u.").append(ForumDatabaseHelper.COL_USER_USERNAME).append(" AS author_username, ")
                    .append("u.").append(ForumDatabaseHelper.COL_USER_AVATAR_COLOR).append(" AS author_avatar_color, ")
                    .append("c.").append(ForumDatabaseHelper.COL_CAT_NAME).append(" AS category_name, ")
                    .append("c.").append(ForumDatabaseHelper.COL_CAT_COLOR).append(" AS category_color, ")
                    .append("(SELECT COUNT(*) FROM ").append(ForumDatabaseHelper.TABLE_LIKES).append(" l WHERE l.post_id = p.id) AS likes_count, ")
                    .append("(SELECT COUNT(*) FROM ").append(ForumDatabaseHelper.TABLE_COMMENTS).append(" cm WHERE cm.post_id = p.id) AS comments_count, ")
                    .append("(SELECT COUNT(*) FROM ").append(ForumDatabaseHelper.TABLE_LIKES).append(" l2 WHERE l2.post_id = p.id AND l2.user_id = ").append(currentUserId).append(") AS liked_by_user ")
                    .append("FROM ").append(ForumDatabaseHelper.TABLE_POSTS).append(" p ")
                    .append("JOIN ").append(ForumDatabaseHelper.TABLE_USERS).append(" u ON p.user_id = u.id ")
                    .append("JOIN ").append(ForumDatabaseHelper.TABLE_CATEGORIES).append(" c ON p.category_id = c.id ")
                    .append("WHERE 1=1 ");

            List<String> selectionArgs = new ArrayList<>();

            if (categoryId > 0) {
                sql.append("AND p.category_id = ? ");
                selectionArgs.add(String.valueOf(categoryId));
            }
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                sql.append("AND (p.title LIKE ? OR p.content LIKE ?) ");
                String pattern = "%" + searchQuery.trim() + "%";
                selectionArgs.add(pattern);
                selectionArgs.add(pattern);
            }
            if (userIdFilter > 0) {
                sql.append("AND p.user_id = ? ");
                selectionArgs.add(String.valueOf(userIdFilter));
            }

            sql.append("ORDER BY p.created_at DESC");

            Cursor cursor = db.rawQuery(sql.toString(), selectionArgs.toArray(new String[0]));
            List<Post> posts = new ArrayList<>();
            while (cursor.moveToNext()) {
                posts.add(cursorToPost(cursor));
            }
            cursor.close();

            mainHandler.post(() -> callback.onSuccess(posts));
        });
    }

    public void getPostById(long postId, long currentUserId, DataCallback<Post> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = "SELECT p.*, " +
                    "u." + ForumDatabaseHelper.COL_USER_DISPLAY_NAME + " AS author_name, " +
                    "u." + ForumDatabaseHelper.COL_USER_USERNAME + " AS author_username, " +
                    "u." + ForumDatabaseHelper.COL_USER_AVATAR_COLOR + " AS author_avatar_color, " +
                    "c." + ForumDatabaseHelper.COL_CAT_NAME + " AS category_name, " +
                    "c." + ForumDatabaseHelper.COL_CAT_COLOR + " AS category_color, " +
                    "(SELECT COUNT(*) FROM " + ForumDatabaseHelper.TABLE_LIKES + " l WHERE l.post_id = p.id) AS likes_count, " +
                    "(SELECT COUNT(*) FROM " + ForumDatabaseHelper.TABLE_COMMENTS + " cm WHERE cm.post_id = p.id) AS comments_count, " +
                    "(SELECT COUNT(*) FROM " + ForumDatabaseHelper.TABLE_LIKES + " l2 WHERE l2.post_id = p.id AND l2.user_id = " + currentUserId + ") AS liked_by_user " +
                    "FROM " + ForumDatabaseHelper.TABLE_POSTS + " p " +
                    "JOIN " + ForumDatabaseHelper.TABLE_USERS + " u ON p.user_id = u.id " +
                    "JOIN " + ForumDatabaseHelper.TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                    "WHERE p.id = ?";

            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(postId)});
            Post post = null;
            if (cursor.moveToFirst()) {
                post = cursorToPost(cursor);
            }
            cursor.close();

            final Post result = post;
            mainHandler.post(() -> {
                if (result != null) {
                    callback.onSuccess(result);
                } else {
                    callback.onError("Публикация не найдена");
                }
            });
        });
    }

    public void createPost(long userId, long categoryId, String title, String content, String imageUriStr, DataCallback<Long> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(ForumDatabaseHelper.COL_POST_USER_ID, userId);
            cv.put(ForumDatabaseHelper.COL_POST_CATEGORY_ID, categoryId);
            cv.put(ForumDatabaseHelper.COL_POST_TITLE, title);
            cv.put(ForumDatabaseHelper.COL_POST_CONTENT, content);
            cv.put(ForumDatabaseHelper.COL_POST_IMAGE_URI, imageUriStr);
            cv.put(ForumDatabaseHelper.COL_POST_CREATED_AT, System.currentTimeMillis());

            long id = db.insert(ForumDatabaseHelper.TABLE_POSTS, null, cv);
            mainHandler.post(() -> {
                if (id != -1) {
                    callback.onSuccess(id);
                } else {
                    callback.onError("Ошибка при создании публикации");
                }
            });
        });
    }

    public void deletePost(long postId, DataCallback<Boolean> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.delete(ForumDatabaseHelper.TABLE_POSTS, ForumDatabaseHelper.COL_POST_ID + " = ?", new String[]{String.valueOf(postId)});
            mainHandler.post(() -> {
                if (rows > 0) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Не удалось удалить публикацию");
                }
            });
        });
    }

    public void toggleLike(long postId, long userId, DataCallback<Boolean> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            Cursor cursor = db.query(
                    ForumDatabaseHelper.TABLE_LIKES,
                    null,
                    ForumDatabaseHelper.COL_LIKE_POST_ID + " = ? AND " + ForumDatabaseHelper.COL_LIKE_USER_ID + " = ?",
                    new String[]{String.valueOf(postId), String.valueOf(userId)},
                    null, null, null
            );
            boolean liked = cursor.getCount() > 0;
            cursor.close();

            boolean newLikedState;
            if (liked) {
                db.delete(
                        ForumDatabaseHelper.TABLE_LIKES,
                        ForumDatabaseHelper.COL_LIKE_POST_ID + " = ? AND " + ForumDatabaseHelper.COL_LIKE_USER_ID + " = ?",
                        new String[]{String.valueOf(postId), String.valueOf(userId)}
                );
                newLikedState = false;
            } else {
                ContentValues cv = new ContentValues();
                cv.put(ForumDatabaseHelper.COL_LIKE_POST_ID, postId);
                cv.put(ForumDatabaseHelper.COL_LIKE_USER_ID, userId);
                cv.put(ForumDatabaseHelper.COL_LIKE_CREATED_AT, System.currentTimeMillis());
                db.insert(ForumDatabaseHelper.TABLE_LIKES, null, cv);
                newLikedState = true;
            }

            mainHandler.post(() -> callback.onSuccess(newLikedState));
        });
    }

    public void getCommentsForPost(long postId, DataCallback<List<Comment>> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = "SELECT cm.*, " +
                    "u." + ForumDatabaseHelper.COL_USER_DISPLAY_NAME + " AS author_name, " +
                    "u." + ForumDatabaseHelper.COL_USER_USERNAME + " AS author_username, " +
                    "u." + ForumDatabaseHelper.COL_USER_AVATAR_COLOR + " AS author_avatar_color " +
                    "FROM " + ForumDatabaseHelper.TABLE_COMMENTS + " cm " +
                    "JOIN " + ForumDatabaseHelper.TABLE_USERS + " u ON cm.user_id = u.id " +
                    "WHERE cm.post_id = ? " +
                    "ORDER BY cm.created_at ASC";

            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(postId)});
            List<Comment> comments = new ArrayList<>();
            while (cursor.moveToNext()) {
                comments.add(cursorToComment(cursor));
            }
            cursor.close();

            mainHandler.post(() -> callback.onSuccess(comments));
        });
    }

    public void addComment(long postId, long userId, String text, DataCallback<Boolean> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(ForumDatabaseHelper.COL_COMMENT_POST_ID, postId);
            cv.put(ForumDatabaseHelper.COL_COMMENT_USER_ID, userId);
            cv.put(ForumDatabaseHelper.COL_COMMENT_TEXT, text);
            cv.put(ForumDatabaseHelper.COL_COMMENT_CREATED_AT, System.currentTimeMillis());

            long id = db.insert(ForumDatabaseHelper.TABLE_COMMENTS, null, cv);
            mainHandler.post(() -> {
                if (id != -1) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Ошибка при добавлении комментария");
                }
            });
        });
    }

    public void deleteComment(long commentId, DataCallback<Boolean> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.delete(ForumDatabaseHelper.TABLE_COMMENTS, ForumDatabaseHelper.COL_COMMENT_ID + " = ?", new String[]{String.valueOf(commentId)});
            mainHandler.post(() -> {
                if (rows > 0) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Не удалось удалить комментарий");
                }
            });
        });
    }

    public void getUserNotifications(long userId, DataCallback<List<Comment>> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = "SELECT cm.*, " +
                    "u." + ForumDatabaseHelper.COL_USER_DISPLAY_NAME + " AS author_name, " +
                    "u." + ForumDatabaseHelper.COL_USER_USERNAME + " AS author_username, " +
                    "u." + ForumDatabaseHelper.COL_USER_AVATAR_COLOR + " AS author_avatar_color, " +
                    "p." + ForumDatabaseHelper.COL_POST_TITLE + " AS post_title " +
                    "FROM " + ForumDatabaseHelper.TABLE_COMMENTS + " cm " +
                    "JOIN " + ForumDatabaseHelper.TABLE_POSTS + " p ON cm.post_id = p.id " +
                    "JOIN " + ForumDatabaseHelper.TABLE_USERS + " u ON cm.user_id = u.id " +
                    "WHERE p.user_id = ? AND cm.user_id != ? " +
                    "ORDER BY cm.created_at DESC";

            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId), String.valueOf(userId)});
            List<Comment> comments = new ArrayList<>();
            while (cursor.moveToNext()) {
                comments.add(cursorToComment(cursor));
            }
            cursor.close();

            mainHandler.post(() -> callback.onSuccess(comments));
        });
    }

    public void getNotificationsForUser(long userId, DataCallback<List<Comment>> callback) {
        getUserNotifications(userId, callback);
    }

    public void getForumStats(DataCallback<ForumStats> callback) {
        executor.execute(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            long usersCount = getCount(db, ForumDatabaseHelper.TABLE_USERS);
            long postsCount = getCount(db, ForumDatabaseHelper.TABLE_POSTS);
            long commentsCount = getCount(db, ForumDatabaseHelper.TABLE_COMMENTS);
            long categoriesCount = getCount(db, ForumDatabaseHelper.TABLE_CATEGORIES);

            ForumStats stats = new ForumStats(usersCount, postsCount, commentsCount, categoriesCount);
            mainHandler.post(() -> callback.onSuccess(stats));
        });
    }

    private long getCount(SQLiteDatabase db, String tableName) {
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + tableName, null);
        long count = 0;
        if (c.moveToFirst()) {
            count = c.getLong(0);
        }
        c.close();
        return count;
    }

    private User cursorToUser(Cursor c) {
        User u = new User();
        u.setId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_ID)));
        u.setUsername(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_USERNAME)));
        u.setDisplayName(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_DISPLAY_NAME)));
        u.setPasswordHash(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_PASSWORD_HASH)));
        u.setBio(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_BIO)));
        u.setAvatarColor(c.getInt(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_AVATAR_COLOR)));
        u.setRole(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_ROLE)));
        u.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_USER_CREATED_AT)));
        return u;
    }

    private Category cursorToCategory(Cursor c) {
        Category cat = new Category();
        cat.setId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_CAT_ID)));
        cat.setName(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_CAT_NAME)));
        cat.setDescription(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_CAT_DESCRIPTION)));
        cat.setColor(c.getInt(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_CAT_COLOR)));
        return cat;
    }

    private Post cursorToPost(Cursor c) {
        Post p = new Post();
        p.setId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_ID)));
        p.setUserId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_USER_ID)));
        p.setCategoryId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_CATEGORY_ID)));
        p.setTitle(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_TITLE)));
        p.setContent(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_CONTENT)));
        p.setImageUri(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_IMAGE_URI)));
        p.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_POST_CREATED_AT)));

        int idxAuthorName = c.getColumnIndex("author_name");
        if (idxAuthorName != -1) p.setAuthorName(c.getString(idxAuthorName));

        int idxAuthorUsername = c.getColumnIndex("author_username");
        if (idxAuthorUsername != -1) p.setAuthorUsername(c.getString(idxAuthorUsername));

        int idxAuthorAvatarColor = c.getColumnIndex("author_avatar_color");
        if (idxAuthorAvatarColor != -1) p.setAuthorAvatarColor(c.getInt(idxAuthorAvatarColor));

        int idxCatName = c.getColumnIndex("category_name");
        if (idxCatName != -1) p.setCategoryName(c.getString(idxCatName));

        int idxCatColor = c.getColumnIndex("category_color");
        if (idxCatColor != -1) p.setCategoryColor(c.getInt(idxCatColor));

        int idxLikesCount = c.getColumnIndex("likes_count");
        if (idxLikesCount != -1) p.setLikesCount(c.getInt(idxLikesCount));

        int idxCommentsCount = c.getColumnIndex("comments_count");
        if (idxCommentsCount != -1) p.setCommentsCount(c.getInt(idxCommentsCount));

        int idxLikedByUser = c.getColumnIndex("liked_by_user");
        if (idxLikedByUser != -1) p.setLikedByCurrentUser(c.getInt(idxLikedByUser) > 0);

        return p;
    }

    private Comment cursorToComment(Cursor c) {
        Comment cm = new Comment();
        cm.setId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_COMMENT_ID)));
        cm.setPostId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_COMMENT_POST_ID)));
        cm.setUserId(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_COMMENT_USER_ID)));
        cm.setText(c.getString(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_COMMENT_TEXT)));
        cm.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(ForumDatabaseHelper.COL_COMMENT_CREATED_AT)));

        int idxAuthorName = c.getColumnIndex("author_name");
        if (idxAuthorName != -1) cm.setAuthorName(c.getString(idxAuthorName));

        int idxAuthorUsername = c.getColumnIndex("author_username");
        if (idxAuthorUsername != -1) cm.setAuthorUsername(c.getString(idxAuthorUsername));

        int idxAuthorAvatarColor = c.getColumnIndex("author_avatar_color");
        if (idxAuthorAvatarColor != -1) cm.setAuthorAvatarColor(c.getInt(idxAuthorAvatarColor));

        int idxPostTitle = c.getColumnIndex("post_title");
        if (idxPostTitle != -1) cm.setPostTitle(c.getString(idxPostTitle));

        return cm;
    }
}
