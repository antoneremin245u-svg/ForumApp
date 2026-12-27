package com.example.forumapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.forumapp.R;
import com.example.forumapp.activities.PostDetailActivity;
import com.example.forumapp.adapters.CommentAdapter;
import com.example.forumapp.models.Comment;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.SessionManager;

import java.util.List;

public class NotificationsFragment extends Fragment {

    private ForumRepository repository;
    private SessionManager sessionManager;
    private CommentAdapter commentAdapter;
    private TextView tvEmptyNotifications;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ForumRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        tvEmptyNotifications = view.findViewById(R.id.tvEmptyNotifications);
        RecyclerView rvNotifications = view.findViewById(R.id.rvNotifications);

        rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        commentAdapter = new CommentAdapter(sessionManager.getUserId(), sessionManager.isAdmin(), true,
                new CommentAdapter.OnCommentActionListener() {
                    @Override
                    public void onCommentClick(Comment comment) {
                        Intent intent = new Intent(requireContext(), PostDetailActivity.class);
                        intent.putExtra(PostDetailActivity.EXTRA_POST_ID, comment.getPostId());
                        startActivity(intent);
                    }

                    @Override
                    public void onDeleteCommentClick(Comment comment, int position) {
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Удалить комментарий?")
                                .setPositiveButton(R.string.btn_delete, (dialog, which) -> repository.deleteComment(comment.getId(), new ForumRepository.DataCallback<>() {
                                    @Override
                                    public void onSuccess(Boolean result) {
                                        loadNotifications();
                                    }

                                    @Override
                                    public void onError(String errorMessage) {
                                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                                    }
                                }))
                                .setNegativeButton(R.string.btn_cancel, null)
                                .show();
                    }
                });
        rvNotifications.setAdapter(commentAdapter);

        loadNotifications();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadNotifications();
    }

    private void loadNotifications() {
        repository.getUserNotifications(sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Comment> comments) {
                if (!isAdded()) return;
                commentAdapter.setComments(comments);
                tvEmptyNotifications.setVisibility(comments.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}