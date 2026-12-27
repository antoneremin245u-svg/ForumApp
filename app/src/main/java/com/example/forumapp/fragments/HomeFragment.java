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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.forumapp.R;
import com.example.forumapp.activities.PostDetailActivity;
import com.example.forumapp.adapters.PostAdapter;
import com.example.forumapp.models.Category;
import com.example.forumapp.models.Post;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class HomeFragment extends Fragment {

    private ForumRepository repository;
    private SessionManager sessionManager;
    private PostAdapter postAdapter;
    private ChipGroup chipGroupCategories;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmptyHome;
    private long selectedCategoryId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ForumRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        chipGroupCategories = view.findViewById(R.id.chipGroupCategories);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshHome);
        tvEmptyHome = view.findViewById(R.id.tvEmptyHome);
        RecyclerView rvPosts = view.findViewById(R.id.rvHomePosts);

        rvPosts.setLayoutManager(new LinearLayoutManager(requireContext()));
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
                                loadPosts();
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
        rvPosts.setAdapter(postAdapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadPosts);
        loadCategories();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadCategories() {
        repository.getAllCategories(new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Category> categories) {
                if (!isAdded()) return;
                chipGroupCategories.removeAllViews();

                Chip allChip = createCategoryChip(-1, getString(R.string.all_categories));
                allChip.setChecked(true);
                chipGroupCategories.addView(allChip);

                for (Category category : categories) {
                    Chip chip = createCategoryChip(category.getId(), category.getName());
                    chipGroupCategories.addView(chip);
                }
            }

            @Override
            public void onError(String errorMessage) {
            }
        });
    }

    private Chip createCategoryChip(long categoryId, String title) {
        Chip chip = new Chip(requireContext());
        chip.setText(title);
        chip.setCheckable(true);
        chip.setOnClickListener(v -> {
            selectedCategoryId = categoryId;
            loadPosts();
        });
        return chip;
    }

    private void loadPosts() {
        swipeRefreshLayout.setRefreshing(true);
        repository.getPosts(selectedCategoryId, "", -1, sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Post> posts) {
                if (!isAdded()) return;
                swipeRefreshLayout.setRefreshing(false);
                postAdapter.setPosts(posts);
                tvEmptyHome.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}