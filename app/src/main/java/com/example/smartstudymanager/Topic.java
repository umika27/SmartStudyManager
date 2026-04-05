package com.example.smartstudymanager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Topic.java
 * Model class representing a Study Topic.
 * Encapsulates all properties and business logic for a single topic.
 */
public class Topic {

    // ─── Constants ────────────────────────────────────────────────────────────
    public static final int DIFFICULTY_EASY   = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD   = 3;

    // ─── Fields ───────────────────────────────────────────────────────────────
    private static int idCounter = 1;

    private final int    id;
    private       String name;
    private       String subject;
    private       int    difficulty;       // 1=Easy, 2=Medium, 3=Hard
    private       long   lastStudiedTime;  // epoch ms, 0 = never studied
    private       int    priority;         // computed priority score

    // ─── Constructors ─────────────────────────────────────────────────────────

    public Topic(String name, String subject, int difficulty) {
        this.id            = idCounter++;
        this.name          = name;
        this.subject       = subject;
        this.difficulty    = difficulty;
        this.lastStudiedTime = 0;
        computePriority();
    }

    // ─── Priority Logic ───────────────────────────────────────────────────────

    /**
     * Priority = difficulty * 10 + hours since last studied (capped at 72)
     * Never-studied topics get a bonus of 72 hours automatically.
     */
    public void computePriority() {
        long hoursSinceStudied;
        if (lastStudiedTime == 0) {
            hoursSinceStudied = 72; // treat as 3 days ago
        } else {
            long diffMs = System.currentTimeMillis() - lastStudiedTime;
            hoursSinceStudied = Math.min(diffMs / (1000 * 60 * 60), 72);
        }
        this.priority = (difficulty * 10) + (int) hoursSinceStudied;
    }

    /** Mark this topic as studied right now and recompute priority. */
    public void markAsStudied() {
        this.lastStudiedTime = System.currentTimeMillis();
        computePriority();
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    public String getDifficultyLabel() {
        switch (difficulty) {
            case DIFFICULTY_EASY:   return "Easy";
            case DIFFICULTY_MEDIUM: return "Medium";
            case DIFFICULTY_HARD:   return "Hard";
            default:               return "Unknown";
        }
    }

    public String getLastStudiedFormatted() {
        if (lastStudiedTime == 0) return "Never studied";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(new Date(lastStudiedTime));
    }

    public String getTimeSinceStudied() {
        if (lastStudiedTime == 0) return "Not yet studied";
        long diffMs = System.currentTimeMillis() - lastStudiedTime;
        long hours  = diffMs / (1000 * 60 * 60);
        long minutes = (diffMs % (1000 * 60 * 60)) / (1000 * 60);
        if (hours == 0) return minutes + " min ago";
        return hours + "h " + minutes + "m ago";
    }

    public String getPriorityLabel() {
        if (priority >= 100) return "🔴 Very High";
        if (priority >= 60)  return "🟠 High";
        if (priority >= 30)  return "🟡 Medium";
        return "🟢 Low";
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int    getId()             { return id; }
    public String getName()           { return name; }
    public String getSubject()        { return subject; }
    public int    getDifficulty()     { return difficulty; }
    public long   getLastStudiedTime(){ return lastStudiedTime; }
    public int    getPriority()       { return priority; }

    public void setName(String name)           { this.name = name; }
    public void setSubject(String subject)     { this.subject = subject; }
    public void setDifficulty(int difficulty)  { this.difficulty = difficulty; computePriority(); }

    @Override
    public String toString() {
        return "Topic{id=" + id + ", name='" + name + "', subject='" + subject
                + "', difficulty=" + getDifficultyLabel()
                + ", priority=" + priority + "}";
    }
}
