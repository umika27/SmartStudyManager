package com.example.smartstudymanager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * TopicManager.java
 * Singleton class that manages the in-memory ArrayList of Topics.
 * Provides CRUD operations, search, and recommendation logic.
 */
public class TopicManager {

    // ─── Singleton ────────────────────────────────────────────────────────────
    private static TopicManager instance;

    public static TopicManager getInstance() {
        if (instance == null) {
            instance = new TopicManager();
        }
        return instance;
    }

    // ─── Data ─────────────────────────────────────────────────────────────────
    private final ArrayList<Topic> topics = new ArrayList<>();

    // Private constructor – seed with sample data for demo
    private TopicManager() {
        seedSampleData();
    }

    private void seedSampleData() {
        topics.add(new Topic("Data Structures", "Computer Science", Topic.DIFFICULTY_HARD));
        topics.add(new Topic("Calculus", "Mathematics", Topic.DIFFICULTY_HARD));
        topics.add(new Topic("Newton's Laws", "Physics", Topic.DIFFICULTY_MEDIUM));
        topics.add(new Topic("SQL Basics", "Database", Topic.DIFFICULTY_EASY));
        topics.add(new Topic("OOP Concepts", "Java Programming", Topic.DIFFICULTY_MEDIUM));
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────

    /** Add a new topic. Returns false if a topic with the same name already exists. */
    public boolean addTopic(Topic topic) {
        for (Topic t : topics) {
            if (t.getName().equalsIgnoreCase(topic.getName())) return false;
        }
        topics.add(topic);
        return true;
    }

    /** Delete topic by id. Returns true if removed. */
    public boolean deleteTopic(int id) {
        for (int i = 0; i < topics.size(); i++) {
            if (topics.get(i).getId() == id) {
                topics.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Find topic by id. Returns null if not found. */
    public Topic getTopicById(int id) {
        for (Topic t : topics) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    /** Return a COPY of all topics (unmodifiable view). */
    public ArrayList<Topic> getAllTopics() {
        return new ArrayList<>(topics);
    }

    /** Return the total number of topics. */
    public int getCount() { return topics.size(); }

    // ─── Search ───────────────────────────────────────────────────────────────

    /**
     * Case-insensitive search by topic name OR subject.
     */
    public ArrayList<Topic> search(String query) {
        ArrayList<Topic> result = new ArrayList<>();
        String lower = query.toLowerCase().trim();
        for (Topic t : topics) {
            if (t.getName().toLowerCase().contains(lower)
                    || t.getSubject().toLowerCase().contains(lower)) {
                result.add(t);
            }
        }
        return result;
    }

    // ─── Recommendation ───────────────────────────────────────────────────────

    /**
     * Recommends the single topic with the highest priority score.
     * Returns null if there are no topics.
     */
    public Topic getRecommendedTopic() {
        if (topics.isEmpty()) return null;
        // Refresh all priorities before comparing
        for (Topic t : topics) t.computePriority();
        Topic best = topics.get(0);
        for (int i = 1; i < topics.size(); i++) {
            if (topics.get(i).getPriority() > best.getPriority()) {
                best = topics.get(i);
            }
        }
        return best;
    }

    /**
     * Returns all topics sorted by priority descending.
     */
    public ArrayList<Topic> getTopicsSortedByPriority() {
        ArrayList<Topic> sorted = new ArrayList<>(topics);
        for (Topic t : sorted) t.computePriority();
        Collections.sort(sorted, new Comparator<Topic>() {
            @Override
            public int compare(Topic a, Topic b) {
                return Integer.compare(b.getPriority(), a.getPriority());
            }
        });
        return sorted;
    }

    /** Mark a topic as studied by id. */
    public boolean markStudied(int id) {
        Topic t = getTopicById(id);
        if (t != null) {
            t.markAsStudied();
            return true;
        }
        return false;
    }

    // ─── Statistics ───────────────────────────────────────────────────────────

    public int countByDifficulty(int difficulty) {
        int count = 0;
        for (Topic t : topics) {
            if (t.getDifficulty() == difficulty) count++;
        }
        return count;
    }

    public int countNeverStudied() {
        int count = 0;
        for (Topic t : topics) {
            if (t.getLastStudiedTime() == 0) count++;
        }
        return count;
    }
}
