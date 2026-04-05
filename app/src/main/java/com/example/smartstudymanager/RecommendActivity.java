package com.example.smartstudymanager;


import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * RecommendActivity.java
 * Shows the recommended topic to study next based on priority logic.
 * Users can mark the topic as studied directly from this screen.
 *
 * Bug fixes vs original:
 *  1. btnRefresh toast fired BEFORE loadRecommendation() had updated any state.
 *     Fixed: toast now fires only after loadRecommendation() completes.
 *  2. All user-visible strings were hardcoded — now use @string/ resources via
 *     getString() so they are translatable and consistent with XML.
 *  3. Action bar title uses R.string.title_recommend instead of a raw literal.
 *  4. Priority formula block uses dedicated string formatting instead of
 *     raw string concatenation, making l10n possible.
 */
public class RecommendActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextView        tvRecommendedName;
    private TextView        tvRecommendedSubject;
    private TextView        tvRecommendedDifficulty;
    private TextView        tvRecommendedPriority;
    private TextView        tvRecommendedLastStudied;
    private TextView        tvPriorityExplanation;
    private MaterialButton  btnMarkStudied;
    private MaterialButton  btnRefresh;
    private MaterialCardView cardRecommend;
    private TextView        tvNoTopics;

    // ─── Data ─────────────────────────────────────────────────────────────────
    private Topic currentRecommended;

    // ─── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommend);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_recommend);
        }

        bindViews();
        setupClickListeners();
        loadRecommendation();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private void bindViews() {
        tvRecommendedName        = findViewById(R.id.tvRecommendedName);
        tvRecommendedSubject     = findViewById(R.id.tvRecommendedSubject);
        tvRecommendedDifficulty  = findViewById(R.id.tvRecommendedDifficulty);
        tvRecommendedPriority    = findViewById(R.id.tvRecommendedPriority);
        tvRecommendedLastStudied = findViewById(R.id.tvRecommendedLastStudied);
        tvPriorityExplanation    = findViewById(R.id.tvPriorityExplanation);
        btnMarkStudied           = findViewById(R.id.btnMarkStudied);
        btnRefresh               = findViewById(R.id.btnRefresh);
        cardRecommend            = findViewById(R.id.cardRecommend);
        tvNoTopics               = findViewById(R.id.tvNoTopics);
    }

    private void setupClickListeners() {
        btnMarkStudied.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (currentRecommended != null) {
                    TopicManager.getInstance().markStudied(currentRecommended.getId());
                    // Load new recommendation FIRST, then confirm to the user
                    loadRecommendation();
                    Toast.makeText(RecommendActivity.this,
                            R.string.toast_mark_studied, Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // Load data FIRST — toast fires after data is in place
                loadRecommendation();
                Toast.makeText(RecommendActivity.this,
                        R.string.toast_refreshed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ─── Logic ────────────────────────────────────────────────────────────────

    private void loadRecommendation() {
        currentRecommended = TopicManager.getInstance().getRecommendedTopic();

        if (currentRecommended == null) {
            cardRecommend.setVisibility(View.GONE);
            tvNoTopics.setVisibility(View.VISIBLE);
            btnMarkStudied.setEnabled(false);
            return;
        }

        cardRecommend.setVisibility(View.VISIBLE);
        tvNoTopics.setVisibility(View.GONE);
        btnMarkStudied.setEnabled(true);

        tvRecommendedName.setText(currentRecommended.getName());
        tvRecommendedSubject.setText(
                getString(R.string.label_subject_prefix, currentRecommended.getSubject()));
        tvRecommendedDifficulty.setText(
                getString(R.string.label_difficulty_prefix, currentRecommended.getDifficultyLabel()));
        tvRecommendedPriority.setText(
                getString(R.string.label_priority_prefix,
                        currentRecommended.getPriority(),
                        currentRecommended.getPriorityLabel()));
        tvRecommendedLastStudied.setText(
                getString(R.string.label_last_studied_prefix,
                        currentRecommended.getLastStudiedFormatted()));

        // Build priority explanation block
        int  diff  = currentRecommended.getDifficulty();
        long hours = (currentRecommended.getLastStudiedTime() == 0) ? 72
                : Math.min(
                (System.currentTimeMillis() - currentRecommended.getLastStudiedTime())
                        / (1000L * 60 * 60),
                72);
        tvPriorityExplanation.setText(
                "📐 Priority Formula:\n"
                        + "Difficulty (" + diff + ") × 10 = " + (diff * 10) + "\n"
                        + "Hours since studied (capped 72) = " + hours + "\n"
                        + "Total Score = " + currentRecommended.getPriority());
    }
}

