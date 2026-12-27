package com.example.forumapp.models;

import java.io.Serializable;

public class Comment implements Serializable {
    private long id;
    private long postId;
    private long userId;
    private String text;
    private long createdAt;

    // Дополнительные поля из таблицы Users
    private String authorName;
    private String authorUsername;
    private int authorAvatarColor;
    private String postTitle; // Для уведомлений и модерации

    public Comment() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPostId() {
        return postId;
    }

    public void setPostId(long postId) {
        this.postId = postId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public int getAuthorAvatarColor() {
        return authorAvatarColor;
    }

    public void setAuthorAvatarColor(int authorAvatarColor) {
        this.authorAvatarColor = authorAvatarColor;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }
}