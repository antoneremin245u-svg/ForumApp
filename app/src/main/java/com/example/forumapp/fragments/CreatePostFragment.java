package com.example.forumapp.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.forumapp.R;
import com.example.forumapp.models.Category;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class CreatePostFragment extends Fragment {

    private ForumRepository repository;
    private SessionManager sessionManager;
    private Spinner spinnerCategory;
    private TextInputLayout tilPostTitle;
    private TextInputLayout tilPostContent;
    private TextInputEditText etPostTitle;
    private TextInputEditText etPostContent;
    private ImageView ivSelectedPostImage;
    private MaterialButton btnRemoveImage;
    private MaterialButton btnPublishPost;

    private final List<Category> categoryList = new ArrayList<>();
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null && isAdded()) {
                    try {
                        requireContext().getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {
                    }
                    selectedImageUri = uri;
                    ivSelectedPostImage.setImageURI(uri);
                    ivSelectedPostImage.setVisibility(View.VISIBLE);
                    btnRemoveImage.setVisibility(View.VISIBLE);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ForumRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        tilPostTitle = view.findViewById(R.id.tilPostTitle);
        tilPostContent = view.findViewById(R.id.tilPostContent);
        etPostTitle = view.findViewById(R.id.etPostTitle);
        etPostContent = view.findViewById(R.id.etPostContent);
        ivSelectedPostImage = view.findViewById(R.id.ivSelectedPostImage);
        MaterialButton btnAttachImage = view.findViewById(R.id.btnAttachImage);
        btnRemoveImage = view.findViewById(R.id.btnRemoveImage);
        btnPublishPost = view.findViewById(R.id.btnPublishPost);

        btnAttachImage.setOnClickListener(v -> pickImageLauncher.launch(new String[]{"image/*"}));
        btnRemoveImage.setOnClickListener(v -> {
            selectedImageUri = null;
            ivSelectedPostImage.setImageDrawable(null);
            ivSelectedPostImage.setVisibility(View.GONE);
            btnRemoveImage.setVisibility(View.GONE);
        });

        btnPublishPost.setOnClickListener(v -> publishPost());
        loadCategories();
    }

    private void loadCategories() {
        repository.getAllCategories(new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(List<Category> categories) {
                if (!isAdded()) return;
                categoryList.clear();
                categoryList.addAll(categories);

                List<String> names = new ArrayList<>();
                for (Category c : categories) {
                    names.add(c.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        names
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategory.setAdapter(adapter);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void publishPost() {
        tilPostTitle.setError(null);
        tilPostContent.setError(null);

        String title = etPostTitle.getText() != null ? etPostTitle.getText().toString().trim() : "";
        String content = etPostContent.getText() != null ? etPostContent.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            tilPostTitle.setError(getString(R.string.error_empty_field));
            return;
        }
        if (TextUtils.isEmpty(content)) {
            tilPostContent.setError(getString(R.string.error_empty_field));
            return;
        }
        if (categoryList.isEmpty()) {
            return;
        }

        int pos = spinnerCategory.getSelectedItemPosition();
        long categoryId = categoryList.get(Math.max(0, pos)).getId();
        String imageUriStr = selectedImageUri != null ? selectedImageUri.toString() : "";

        btnPublishPost.setEnabled(false);
        repository.createPost(sessionManager.getUserId(), categoryId, title, content, imageUriStr, new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(Long postId) {
                if (!isAdded()) return;
                btnPublishPost.setEnabled(true);
                Toast.makeText(requireContext(), R.string.msg_post_published, Toast.LENGTH_SHORT).show();

                etPostTitle.setText("");
                etPostContent.setText("");
                selectedImageUri = null;
                ivSelectedPostImage.setVisibility(View.GONE);
                btnRemoveImage.setVisibility(View.GONE);

                BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottomNavigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_home);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                btnPublishPost.setEnabled(true);
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}