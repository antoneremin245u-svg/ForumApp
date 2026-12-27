package com.example.forumapp.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.forumapp.R;
import com.example.forumapp.models.Comment;
import com.example.forumapp.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    public interface OnCommentActionListener {
        void onCommentClick(Comment comment);
        void onDeleteCommentClick(Comment comment, int position);
    }

    private final List<Comment> comments = new ArrayList<>();
    private final long currentUserId;
    private final boolean isAdmin;
    private final boolean showPostTitle;
    private final OnCommentActionListener listener;

    public CommentAdapter(long currentUserId, boolean isAdmin, boolean showPostTitle, OnCommentActionListener listener) {
        this.currentUserId = currentUserId;
        this.isAdmin = isAdmin;
        this.showPostTitle = showPostTitle;
        this.listener = listener;
    }

    public void setComments(List<Comment> newComments) {
        comments.clear();
        if (newComments != null) {
            comments.addAll(newComments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = comments.get(position);

        FormatUtils.bindAvatar(holder.tvAuthorAvatar, comment.getAuthorName(), comment.getAuthorAvatarColor());
        holder.tvAuthorName.setText(comment.getAuthorName());
        holder.tvTime.setText(FormatUtils.formatRelativeTime(comment.getCreatedAt()));
        holder.tvText.setText(comment.getText());

        if (showPostTitle && !TextUtils.isEmpty(comment.getPostTitle())) {
            holder.tvPostTitle.setVisibility(View.VISIBLE);
            holder.tvPostTitle.setText("К посту: " + comment.getPostTitle());
        } else {
            holder.tvPostTitle.setVisibility(View.GONE);
        }

        boolean canDelete = isAdmin || comment.getUserId() == currentUserId;
        holder.tvDeleteComment.setVisibility(canDelete ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCommentClick(comment);
        });

        holder.tvDeleteComment.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteCommentClick(comment, holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthorAvatar;
        TextView tvAuthorName;
        TextView tvTime;
        TextView tvPostTitle;
        TextView tvText;
        TextView tvDeleteComment;

        CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthorAvatar = itemView.findViewById(R.id.tvCommentAuthorAvatar);
            tvAuthorName = itemView.findViewById(R.id.tvCommentAuthorName);
            tvTime = itemView.findViewById(R.id.tvCommentTime);
            tvPostTitle = itemView.findViewById(R.id.tvCommentPostTitle);
            tvText = itemView.findViewById(R.id.tvCommentText);
            tvDeleteComment = itemView.findViewById(R.id.tvDeleteComment);
        }
    }
}