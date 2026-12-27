package com.example.forumapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.example.forumapp.adapters.PostAdapter;
import com.example.forumapp.models.Post;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.SessionManager;

import java.util.List;

public class SearchFragment extends Fragment {

    private ForumRepository repository;
    private SessionManager sessionManager;
    private PostAdapter postAdapter;
    private EditText etSearchQuery;
    private TextView tvEmptySearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ForumRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        etSearchQuery = view.findViewById(R.id.etSearchQuery);
        tvEmptySearch = view.findViewById(R.id.tvEmptySearch);
        RecyclerView rvSearchResults = view.findViewById(R.id.rvSearchResults);

        rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        postAdapter = new PostAdapter(sessionManager.getUserId(), sessionManager.isAdmin(), new PostAdapter.OnPostActionListener() {
            @Override
            public void onPostClick(Post post) {
                Intent intent = new Intent(requireContext(), PostDetailActivity.class);
                intent.putExtra(PostDetailActivity.EXTRA_POST_ID, post.getId());
                startActivity(intent);
            }

            @Override
            public void onLikeClick(Post post, int position) {
                repository.toggleLike(post.getId(), sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
                    @Override
                    public void onSuccess(Boolean liked) {
                        post.setLikedByCurrentUser(liked);
                        post.setLikesCount(post.getLikesCount() + (liked ? 1 : -1));
                        postAdapter.notifyItemChanged(position);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onDeleteClick(Post post, int position) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Удалить публикацию?")
                        .setMessage("Это действие нельзя отменить.")
                        .setPositiveButton(R.string.btn_delete, (dialog, which) -> repository.deletePost(post.getId(), new ForumRepository.DataCallback<>() {
                            @Override
                            public void onSuccess(Boolean result) {
                                performSearch(etSearchQuery.getText().toString().trim());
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
        rvSearchResults.setAdapter(postAdapter);

        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        performSearch("");
    }

    @Override
    public void onResume() {
        super.onResume();
        if (etSearchQuery != null) {
            performSearch(etSearchQuery.getText().toString().trim());
        }
    }

    private void performSearch(String query) {
        repository.getPosts(-1, query, -1, sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Post> posts) {
                if (!isAdded()) return;
                postAdapter.setPosts(posts);
                tvEmptySearch.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}