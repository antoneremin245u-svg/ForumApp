package com.example.forumapp.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.forumapp.R;
import com.example.forumapp.activities.AdminActivity;
import com.example.forumapp.activities.LoginActivity;
import com.example.forumapp.activities.PostDetailActivity;
import com.example.forumapp.adapters.PostAdapter;
import com.example.forumapp.models.Post;
import com.example.forumapp.models.User;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.FormatUtils;
import com.example.forumapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ProfileFragment extends Fragment {

    private ForumRepository repository;
    private SessionManager sessionManager;
    private PostAdapter postAdapter;

    private TextView tvProfileAvatar;
    private TextView tvProfileDisplayName;
    private TextView tvProfileUsername;
    private TextView tvProfileBio;
    private TextView tvAdminPanelBtn;
    private TextView tvEmptyMyPosts;
    private SwitchMaterial switchDarkMode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ForumRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        tvProfileAvatar = view.findViewById(R.id.tvProfileAvatar);
        tvProfileDisplayName = view.findViewById(R.id.tvProfileDisplayName);
        tvProfileUsername = view.findViewById(R.id.tvProfileUsername);
        tvProfileBio = view.findViewById(R.id.tvProfileBio);
        tvAdminPanelBtn = view.findViewById(R.id.tvAdminPanelBtn);
        tvEmptyMyPosts = view.findViewById(R.id.tvEmptyMyPosts);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        MaterialButton btnEditProfile = view.findViewById(R.id.btnEditProfile);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);
        RecyclerView rvMyPosts = view.findViewById(R.id.rvMyPosts);

        rvMyPosts.setLayoutManager(new LinearLayoutManager(requireContext()));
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
                                loadMyPosts();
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
        rvMyPosts.setAdapter(postAdapter);

        switchDarkMode.setChecked(sessionManager.isDarkMode());
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnLogout.setOnClickListener(v -> confirmLogout());
        tvAdminPanelBtn.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AdminActivity.class));
        });

        loadUserData();
        loadMyPosts();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
        loadMyPosts();
    }

    private void loadUserData() {
        repository.getUserById(sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                FormatUtils.bindAvatar(tvProfileAvatar, user.getDisplayName(), user.getAvatarColor());
                tvProfileDisplayName.setText(user.getDisplayName());
                tvProfileUsername.setText("@" + user.getUsername());
                tvProfileBio.setText(user.getBio());

                boolean isAdmin = "admin".equalsIgnoreCase(user.getRole());
                tvAdminPanelBtn.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
            }
        });
    }

    private void loadMyPosts() {
        repository.getPosts(-1, "", sessionManager.getUserId(), sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Post> posts) {
                if (!isAdded()) return;
                postAdapter.setPosts(posts);
                tvEmptyMyPosts.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditProfileDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_edit_profile);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputLayout tilName = dialog.findViewById(R.id.tilEditDisplayName);
        TextInputLayout tilBio = dialog.findViewById(R.id.tilEditBio);
        TextInputEditText etName = dialog.findViewById(R.id.etEditDisplayName);
        TextInputEditText etBio = dialog.findViewById(R.id.etEditBio);
        MaterialButton btnSave = dialog.findViewById(R.id.btnSaveProfile);

        etName.setText(tvProfileDisplayName.getText());
        etBio.setText(tvProfileBio.getText());

        btnSave.setOnClickListener(v -> {
            tilName.setError(null);
            String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
            String newBio = etBio.getText() != null ? etBio.getText().toString().trim() : "";

            if (TextUtils.isEmpty(newName)) {
                tilName.setError(getString(R.string.error_empty_field));
                return;
            }

            repository.getUserById(sessionManager.getUserId(), new ForumRepository.DataCallback<>() {
                @Override
                public void onSuccess(User user) {
                    repository.updateUserProfile(user.getId(), newName, newBio, user.getAvatarColor(), new ForumRepository.DataCallback<>() {
                        @Override
                        public void onSuccess(User updatedUser) {
                            dialog.dismiss();
                            loadUserData();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onError(String errorMessage) {
                }
            });
        });

        dialog.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Выход из аккаунта")
                .setMessage("Вы действительно хотите выйти?")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}