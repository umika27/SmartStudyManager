package com.example.smartstudymanager;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

/**
 * ViewTopicsActivity.java
 * Displays all stored topics sorted by priority.
 * Users can long-press to delete or mark a topic as studied.
 */
public class ViewTopicsActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private ListView      listView;
    private TextView      tvEmpty;

    // ─── Data ─────────────────────────────────────────────────────────────────
    private TopicAdapter      adapter;
    private ArrayList<Topic>  topicList;

    // ─── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_topics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("All Topics (by Priority)");
        }

        listView = findViewById(R.id.listViewTopics);
        tvEmpty  = findViewById(R.id.tvEmpty);

        loadTopics();
        setupListListeners();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    @Override
    protected void onResume() {
        super.onResume();
        loadTopics();
    }

    // ─── Data ─────────────────────────────────────────────────────────────────

    private void loadTopics() {
        topicList = TopicManager.getInstance().getTopicsSortedByPriority();
        if (adapter == null) {
            adapter = new TopicAdapter(this, topicList);
            listView.setAdapter(adapter);
        } else {
            adapter.updateData(topicList);
        }
        tvEmpty.setVisibility(topicList.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(topicList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ─── Interaction ──────────────────────────────────────────────────────────

    private void setupListListeners() {
        // Long press → options dialog
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Topic topic = topicList.get(position);
                showOptionsDialog(topic);
                return true;
            }
        });
    }

    private void showOptionsDialog(final Topic topic) {
        String[] options = {"✅ Mark as Studied", "🗑️ Delete Topic", "Cancel"};
        new AlertDialog.Builder(this)
                .setTitle(topic.getName())
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            markStudied(topic);
                        } else if (which == 1) {
                            confirmDelete(topic);
                        }
                    }
                })
                .show();
    }

    private void markStudied(Topic topic) {
        TopicManager.getInstance().markStudied(topic.getId());
        Toast.makeText(this, "✅ Marked \"" + topic.getName() + "\" as studied!", Toast.LENGTH_SHORT).show();
        loadTopics();
    }

    private void confirmDelete(final Topic topic) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Topic")
                .setMessage("Are you sure you want to delete \"" + topic.getName() + "\"?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        TopicManager.getInstance().deleteTopic(topic.getId());
                        Toast.makeText(ViewTopicsActivity.this,
                                "🗑️ \"" + topic.getName() + "\" deleted.", Toast.LENGTH_SHORT).show();
                        loadTopics();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
