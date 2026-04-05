package com.example.smartstudymanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * MainActivity.java
 * Dashboard / Home screen.
 * Shows summary statistics and navigation buttons to all features.
 */
public class MainActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextView      tvTotalTopics;
    private TextView      tvEasyCount;
    private TextView      tvMediumCount;
    private TextView      tvHardCount;
    private TextView      tvNeverStudied;
    private TextView      tvRecommendedTopic;
    private MaterialButton btnAddTopic;
    private MaterialButton btnViewAll;
    private MaterialButton btnSearch;
    private MaterialButton btnRecommend;

    // ─── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats every time we return to this screen
        refreshDashboard();
    }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private void bindViews() {
        tvTotalTopics      = findViewById(R.id.tvTotalTopics);
        tvEasyCount        = findViewById(R.id.tvEasyCount);
        tvMediumCount      = findViewById(R.id.tvMediumCount);
        tvHardCount        = findViewById(R.id.tvHardCount);
        tvNeverStudied     = findViewById(R.id.tvNeverStudied);
        tvRecommendedTopic = findViewById(R.id.tvRecommendedTopic);
        btnAddTopic        = findViewById(R.id.btnAddTopic);
        btnViewAll         = findViewById(R.id.btnViewAll);
        btnSearch          = findViewById(R.id.btnSearch);
        btnRecommend       = findViewById(R.id.btnRecommend);
    }

    private void setupClickListeners() {
        btnAddTopic.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddTopicActivity.class));
            }
        });

        btnViewAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ViewTopicsActivity.class));
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SearchActivity.class));
            }
        });

        btnRecommend.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RecommendActivity.class));
            }
        });
    }

    // ─── Dashboard Refresh ────────────────────────────────────────────────────

    private void refreshDashboard() {
        TopicManager mgr = TopicManager.getInstance();

        tvTotalTopics.setText(String.valueOf(mgr.getCount()));
        tvEasyCount.setText(String.valueOf(mgr.countByDifficulty(Topic.DIFFICULTY_EASY)));
        tvMediumCount.setText(String.valueOf(mgr.countByDifficulty(Topic.DIFFICULTY_MEDIUM)));
        tvHardCount.setText(String.valueOf(mgr.countByDifficulty(Topic.DIFFICULTY_HARD)));
        tvNeverStudied.setText(String.valueOf(mgr.countNeverStudied()));

        Topic recommended = mgr.getRecommendedTopic();
        if (recommended != null) {
            tvRecommendedTopic.setText(recommended.getName()
                    + " (" + recommended.getSubject() + ")");
        } else {
            tvRecommendedTopic.setText("No topics yet");
        }
    }
}
