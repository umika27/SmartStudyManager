package com.example.smartstudymanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.ArrayList;

/**
 * TopicAdapter.java
 * Custom ArrayAdapter that inflates a custom list item layout
 * to display each Topic's details in a ListView.
 */
public class TopicAdapter extends ArrayAdapter<Topic> {

    private final Context        context;
    private       ArrayList<Topic> data;

    public TopicAdapter(Context context, ArrayList<Topic> data) {
        super(context, R.layout.list_item_topic, data);
        this.context = context;
        this.data    = data;
    }

    /** Update the adapter's data and refresh the list. */
    public void updateData(ArrayList<Topic> newData) {
        this.data = newData;
        clear();
        addAll(newData);
        notifyDataSetChanged();
    }

    // ─── ViewHolder Pattern ───────────────────────────────────────────────────

    static class ViewHolder {
        TextView tvTopicName;
        TextView tvSubject;
        TextView tvDifficulty;
        TextView tvPriority;
        TextView tvLastStudied;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.list_item_topic, parent, false);

            holder = new ViewHolder();
            holder.tvTopicName   = convertView.findViewById(R.id.tvTopicName);
            holder.tvSubject     = convertView.findViewById(R.id.tvSubject);
            holder.tvDifficulty  = convertView.findViewById(R.id.tvDifficulty);
            holder.tvPriority    = convertView.findViewById(R.id.tvPriority);
            holder.tvLastStudied = convertView.findViewById(R.id.tvLastStudied);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Topic topic = data.get(position);

        holder.tvTopicName.setText(topic.getName());
        holder.tvSubject.setText(topic.getSubject());
        holder.tvDifficulty.setText("Difficulty: " + topic.getDifficultyLabel());
        holder.tvPriority.setText("Priority: " + topic.getPriorityLabel());
        holder.tvLastStudied.setText("Last studied: " + topic.getTimeSinceStudied());

        return convertView;
    }
}
