package com.example.forumapp.activities;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.forumapp.R;
import com.example.forumapp.repository.ForumRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AdminActivity extends AppCompatActivity {

    private ForumRepository repository;
    private TextView tvStatsContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        repository = new ForumRepository(this);

        ImageButton btnBack = findViewById(R.id.btnBackAdmin);
        tvStatsContent = findViewById(R.id.tvStatsContent);
        MaterialButton btnAddCategory = findViewById(R.id.btnAddCategoryClick);

        btnBack.setOnClickListener(v -> finish());
        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        loadStats();
    }

    private void loadStats() {
        repository.getForumStats(new ForumRepository.DataCallback<>() {
            @Override
            public void onSuccess(ForumRepository.ForumStats stats) {
                String text = "Пользователей: " + stats.usersCount + "\n" +
                        "Публикаций: " + stats.postsCount + "\n" +
                        "Комментариев: " + stats.commentsCount + "\n" +
                        "Категорий: " + stats.categoriesCount;
                tvStatsContent.setText(text);
            }

            @Override
            public void onError(String errorMessage) {
                tvStatsContent.setText("Не удалось загрузить статистику");
            }
        });
    }

    private void showAddCategoryDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_category);
        dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputLayout tilName = dialog.findViewById(R.id.tilCatName);
        TextInputLayout tilDesc = dialog.findViewById(R.id.tilCatDesc);
        TextInputEditText etName = dialog.findViewById(R.id.etCatName);
        TextInputEditText etDesc = dialog.findViewById(R.id.etCatDesc);
        MaterialButton btnSave = dialog.findViewById(R.id.btnSaveCategory);

        btnSave.setOnClickListener(v -> {
            tilName.setError(null);
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

            if (TextUtils.isEmpty(name)) {
                tilName.setError(getString(R.string.error_empty_field));
                return;
            }

            repository.addCategory(name, desc, 0xFF4F46E5, new ForumRepository.DataCallback<>() {
                @Override
                public void onSuccess(Boolean result) {
                    dialog.dismiss();
                    Toast.makeText(AdminActivity.this, "Категория добавлена", Toast.LENGTH_SHORT).show();
                    loadStats();
                }

                @Override
                public void onError(String errorMessage) {
                    Toast.makeText(AdminActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }
}