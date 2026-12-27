package com.example.forumapp.adapters;

import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.forumapp.R;
import com.example.forumapp.models.Post;
import com.example.forumapp.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    public interface OnPostActionListener {
        void onPostClick(Post post);
        void onLikeClick(Post post, int position);
        void onDeleteClick(Post post, int position);
    }

    private final List<Post> posts = new ArrayList<>();
    private final long currentUserId;
    private final boolean isAdmin;
    private final OnPostActionListener listener;

    public PostAdapter(long currentUserId, boolean isAdmin, OnPostActionListener listener) {
        this.currentUserId = currentUserId;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void setPosts(List<Post> newPosts) {
        posts.clear();
        if (newPosts != null) {
            posts.addAll(newPosts);
        }
        notifyDataSetChanged();
    }

    public Post getItem(int position) {
        return posts.get(position);
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = posts.get(position);

        FormatUtils.bindAvatar(holder.tvAuthorAvatar, post.getAuthorName(), post.getAuthorAvatarColor());
        holder.tvAuthorName.setText(post.getAuthorName());
        holder.tvTime.setText(FormatUtils.formatRelativeTime(post.getCreatedAt()));

        holder.tvCategoryBadge.setText(post.getCategoryName());
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.RECTANGLE);
        badgeBg.setCornerRadius(16f);
        badgeBg.setColor(post.getCategoryColor() != 0 ? post.getCategoryColor() : 0xFF4F46E5);
        holder.tvCategoryBadge.setBackground(badgeBg);

        holder.tvTitle.setText(post.getTitle());
        holder.tvContent.setText(post.getContent());

        if (!TextUtils.isEmpty(post.getImageUri())) {
            holder.ivPostImage.setVisibility(View.VISIBLE);
            try {
                holder.ivPostImage.setImageURI(Uri.parse(post.getImageUri()));
            } catch (Exception e) {
                holder.ivPostImage.setVisibility(View.GONE);
            }
        } else {
            holder.ivPostImage.setVisibility(View.GONE);
        }

        holder.tvLikesCount.setText(String.valueOf(post.getLikesCount()));
        holder.tvCommentsCount.setText(String.valueOf(post.getCommentsCount()));

        if (post.isLikedByCurrentUser()) {
            holder.ivLikeIcon.setImageResource(R.drawable.ic_heart_filled);
            holder.ivLikeIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.like_active));
            holder.tvLikesCount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.like_active));
        } else {
            holder.ivLikeIcon.setImageResource(R.drawable.ic_heart_outline);
            holder.ivLikeIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            holder.tvLikesCount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
        }

        boolean canDelete = isAdmin || post.getUserId() == currentUserId;
        holder.tvDeletePost.setVisibility(canDelete ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPostClick(post);
        });

        holder.btnLikeContainer.setOnClickListener(v -> {
            if (listener != null) listener.onLikeClick(post, holder.getAdapterPosition());
        });

        holder.tvDeletePost.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(post, holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthorAvatar;
        TextView tvAuthorName;
        TextView tvTime;
        TextView tvCategoryBadge;
        TextView tvTitle;
        TextView tvContent;
        ImageView ivPostImage;
        LinearLayout btnLikeContainer;
        ImageView ivLikeIcon;
        TextView tvLikesCount;
        TextView tvCommentsCount;
        TextView tvDeletePost;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthorAvatar = itemView.findViewById(R.id.tvPostAuthorAvatar);
            tvAuthorName = itemView.findViewById(R.id.tvPostAuthorName);
            tvTime = itemView.findViewById(R.id.tvPostTime);
            tvCategoryBadge = itemView.findViewById(R.id.tvPostCategoryBadge);
            tvTitle = itemView.findViewById(R.id.tvPostTitle);
            tvContent = itemView.findViewById(R.id.tvPostContent);
            ivPostImage = itemView.findViewById(R.id.ivPostImage);
            btnLikeContainer = itemView.findViewById(R.id.btnLikeContainer);
            ivLikeIcon = itemView.findViewById(R.id.ivLikeIcon);
            tvLikesCount = itemView.findViewById(R.id.tvLikesCount);
            tvCommentsCount = itemView.findViewById(R.id.tvCommentsCount);
            tvDeletePost = itemView.findViewById(R.id.tvDeletePost);
        }
    }
}