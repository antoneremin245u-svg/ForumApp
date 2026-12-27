package com.example.forumapp.activities;

import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.forumapp.R;
import com.example.forumapp.adapters.CommentAdapter;
import com.example.forumapp.models.Comment;
import com.example.forumapp.models.Post;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.FormatUtils;
import com.example.forumapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class PostDetailActivity extends AppCompatActivity {

    public static final String EXTRA_POST_ID = "extra_post_id";

    private long postId;
    private ForumRepository repository;
    private SessionManager sessionManager;
    private Post currentPost;

    private TextView tvAuthorAvatar;
    private TextView tvAuthorName;
    private TextView tvTime;
    private TextView tvCategoryBadge;
    private TextView tvTitle;
    private TextView tvContent;
    private ImageView ivDetailImage;
    private ImageView ivLikeIcon;
    private TextView tvLikesCount;
    private TextView tvDeletePost;
    private TextView tvNoComments;
    private EditText etNewComment;
    private MaterialButton btnSendComment;
    private CommentAdapter commentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);

        postId = getIntent().getLongExtra(EXTRA_POST_ID, -1);
        if (postId == -1) {
            finish();
            return;
        }

        repository = new ForumRepository(this);
        sessionManager = new SessionManager(this);

        ImageButton btnBack = findViewById(R.id.btnBackDetail);
        tvAuthorAvatar = findViewById(R.id.tvDetailAuthorAvatar);
        tvAuthorName = findViewById(R.id.tvDetailAuthorName);
        tvTime = findViewById(R.id.tvDetailTime);
        tvCategoryBadge = findViewById(R.id.tvDetailCategoryBadge);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvContent = findViewById(R.id.tvDetailContent);
        ivDetailImage = findViewById(R.id.ivDetailImage);
        LinearLayout btnDetailLike = findViewById(R.id.btnDetailLike);
        ivLikeIcon = findViewById(R.id.ivDetailLikeIcon);
        tvLikesCount = findViewById(R.id.tvDetailLikesCount);
        tvDeletePost = findViewById(R.id.tvDetailDeletePost);
        tvNoComments = findViewById(R.id.tvNoComments);
        etNewComment = findViewById(R.id.etNewComment);
        btnSendComment = findViewById(R.id.btnSendComment);

        RecyclerView rvComments = findViewById(R.id.rvDetailComments);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(sessionManager.getUserId(), sessionManager.isAdmin(), false,
                new CommentAdapter.OnCommentActionListener() {
                    @Override
                    public void onCommentClick(Comment comment) {
                    }

                    @Override
                    public void onDeleteCommentClick(Comment comment, int position) {
                        confirmDeleteComment(comment);
                    }
                });
        rvComments.setAdapter(commentAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnDetailLike.setOnClickListener(v -> togglePostLike());
        tvDeletePost.setOnClickListener(v -> confirmDeletePost());
        btnSendComment.setOnClickListener(v -> sendComment());

        loadPostData();
        loadComments();
    }

    private void loadPostData() {
        repository.getPostById(postId, sessionManager.getUserId(), new ForumRepository.DataCallback<Post>() {
            @Override
            public void onSuccess(Post post) {
                currentPost = post;
                FormatUtils.bindAvatar(tvAuthorAvatar, post.getAuthorName(), post.getAuthorAvatarColor());
                tvAuthorName.setText(post.getAuthorName());
                tvTime.setText(FormatUtils.formatRelativeTime(post.getCreatedAt()));

                tvCategoryBadge.setText(post.getCategoryName());
                GradientDrawable badgeBg = new GradientDrawable();
                badgeBg.setShape(GradientDrawable.RECTANGLE);
                badgeBg.setCornerRadius(16f);
                badgeBg.setColor(post.getCategoryColor() != 0 ? post.getCategoryColor() : 0xFF4F46E5);
                tvCategoryBadge.setBackground(badgeBg);

                tvTitle.setText(post.getTitle());
                tvContent.setText(post.getContent());

                if (!TextUtils.isEmpty(post.getImageUri())) {
                    ivDetailImage.setVisibility(View.VISIBLE);
                    try {
                        ivDetailImage.setImageURI(Uri.parse(post.getImageUri()));
                    } catch (Exception e) {
                        ivDetailImage.setVisibility(View.GONE);
                    }
                } else {
                    ivDetailImage.setVisibility(View.GONE);
                }

                updateLikeUi(post);

                boolean canDelete = sessionManager.isAdmin() || post.getUserId() == sessionManager.getUserId();
                tvDeletePost.setVisibility(canDelete ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void updateLikeUi(Post post) {
        tvLikesCount.setText(String.valueOf(post.getLikesCount()));
        if (post.isLikedByCurrentUser()) {
            ivLikeIcon.setImageResource(R.drawable.ic_heart_filled);
            ivLikeIcon.setColorFilter(ContextCompat.getColor(this, R.color.like_active));
            tvLikesCount.setTextColor(ContextCompat.getColor(this, R.color.like_active));
        } else {
            ivLikeIcon.setImageResource(R.drawable.ic_heart_outline);
            ivLikeIcon.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            tvLikesCount.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        }
    }

    private void togglePostLike() {
        if (currentPost == null) return;
        repository.toggleLike(postId, sessionManager.getUserId(), new ForumRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean liked) {
                currentPost.setLikedByCurrentUser(liked);
                currentPost.setLikesCount(currentPost.getLikesCount() + (liked ? 1 : -1));
                updateLikeUi(currentPost);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadComments() {
        repository.getCommentsForPost(postId, new ForumRepository.DataCallback<List<Comment>>() {
            @Override
            public void onSuccess(List<Comment> comments) {
                commentAdapter.setComments(comments);
                tvNoComments.setVisibility(comments.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendComment() {
        String text = etNewComment.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            return;
        }
        btnSendComment.setEnabled(false);
        repository.addComment(postId, sessionManager.getUserId(), text, new ForumRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                btnSendComment.setEnabled(true);
                etNewComment.setText("");
                loadComments();
            }

            @Override
            public void onError(String errorMessage) {
                btnSendComment.setEnabled(true);
                Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeletePost() {
        new AlertDialog.Builder(this)
                .setTitle("Удалить публикацию?")
                .setMessage("Это действие нельзя отменить.")
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    repository.deletePost(postId, new ForumRepository.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            finish();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void confirmDeleteComment(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить комментарий?")
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    repository.deleteComment(comment.getId(), new ForumRepository.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            loadComments();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(PostDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}