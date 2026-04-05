package com.example.smartstudymanager;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;

/**
 * SearchActivity.java
 * Real-time search screen. Filters topics by name or subject as the user types.
 * Long-press on a result to delete it.
 *
 * Bug fixes vs original:
 *  1. Empty query now shows a prompt ("Type above to search") instead of dumping
 *     all topics — avoids the misleading "N topics found" state when nothing
 *     has been searched yet.
 *  2. tvEmpty is shown/hidden correctly when a real search has no matches.
 *  3. adapter.getItem(position) used instead of a stale local list reference.
 *  4. All user-visible strings pulled from @string/ resources.
 *  5. Delete dialog uses parameterised string (topic name injected via getString).
 *  6. Toast uses parameterised string resource.
 *  7. Action bar title uses string resource.
 */
public class SearchActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextInputEditText etSearch;
    private ListView          listView;
    private TextView          tvSearchInfo;
    private TextView          tvEmpty;

    // ─── Data ─────────────────────────────────────────────────────────────────
    private TopicAdapter adapter;

    // ─── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_search);
        }

        bindViews();

        // Start with an empty adapter — user must type to see results
        adapter = new TopicAdapter(this, new ArrayList<Topic>());
        listView.setAdapter(adapter);

        // Status line: prompt user to type
        tvSearchInfo.setText(R.string.search_prompt);
        tvEmpty.setVisibility(View.GONE);
        listView.setVisibility(View.GONE);

        setupSearchListener();
        setupListListeners();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private void bindViews() {
        etSearch     = findViewById(R.id.etSearch);
        listView     = findViewById(R.id.listViewSearch);
        tvSearchInfo = findViewById(R.id.tvSearchInfo);
        tvEmpty      = findViewById(R.id.tvEmpty);
    }

    // ─── Search ───────────────────────────────────────────────────────────────

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                performSearch(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            // No query typed yet — hide list and show prompt
            adapter.updateData(new ArrayList<Topic>());
            tvSearchInfo.setText(R.string.search_prompt);
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.GONE);
            return;
        }

        ArrayList<Topic> results = TopicManager.getInstance().search(query);
        adapter.updateData(results);

        if (results.isEmpty()) {
            // Query typed but nothing matched
            tvSearchInfo.setText(getString(R.string.search_results_count, 0));
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvSearchInfo.setText(getString(R.string.search_results_count, results.size()));
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

    // ─── Delete via Long Press ────────────────────────────────────────────────

    private void setupListListeners() {
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view,
                                           int position, long id) {
                // Use adapter.getItem() — always in sync, never stale
                final Topic topic = adapter.getItem(position);
                if (topic == null) return false;
                confirmDelete(topic);
                return true;
            }
        });
    }

    private void confirmDelete(final Topic topic) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, topic.getName()))
                .setPositiveButton(R.string.btn_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        TopicManager.getInstance().deleteTopic(topic.getId());
                        Toast.makeText(
                                SearchActivity.this,
                                getString(R.string.toast_deleted, topic.getName()),
                                Toast.LENGTH_SHORT).show();

                        // Re-run current search so list reflects the deletion
                        String currentQuery = etSearch.getText() != null
                                ? etSearch.getText().toString() : "";
                        performSearch(currentQuery);
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}

