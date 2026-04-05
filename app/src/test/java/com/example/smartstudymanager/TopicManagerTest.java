package com.example.smartstudymanager;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * TopicManagerTest.java
 * Unit tests for Topic model and TopicManager business logic.
 * Run with: ./gradlew test
 */
public class TopicManagerTest {

    // ─── Setup ────────────────────────────────────────────────────────────────
    // NOTE: TopicManager is a singleton seeded with 5 demo topics.
    // These tests work with that seeded state.

    @Before
    public void setUp() {
        // Reset is not possible without package-private accessor; tests account for seed data.
    }

    // ─── Topic Model Tests ────────────────────────────────────────────────────

    @Test
    public void topic_difficultyLabelEasy() {
        Topic t = new Topic("Algebra", "Maths", Topic.DIFFICULTY_EASY);
        assertEquals("Easy", t.getDifficultyLabel());
    }

    @Test
    public void topic_difficultyLabelMedium() {
        Topic t = new Topic("Thermodynamics", "Physics", Topic.DIFFICULTY_MEDIUM);
        assertEquals("Medium", t.getDifficultyLabel());
    }

    @Test
    public void topic_difficultyLabelHard() {
        Topic t = new Topic("Quantum Mechanics", "Physics", Topic.DIFFICULTY_HARD);
        assertEquals("Hard", t.getDifficultyLabel());
    }

    @Test
    public void topic_neverStudied_lastStudiedFormatted() {
        Topic t = new Topic("Chemistry", "Science", Topic.DIFFICULTY_EASY);
        assertEquals("Never studied", t.getLastStudiedFormatted());
    }

    @Test
    public void topic_markAsStudied_updatesLastStudiedTime() {
        Topic t = new Topic("History", "Humanities", Topic.DIFFICULTY_EASY);
        assertEquals(0, t.getLastStudiedTime());
        t.markAsStudied();
        assertTrue(t.getLastStudiedTime() > 0);
    }

    @Test
    public void topic_markAsStudied_reducePriority() {
        Topic t = new Topic("Biology", "Science", Topic.DIFFICULTY_MEDIUM);
        int priorityBefore = t.getPriority();
        t.markAsStudied();
        // After marking studied, hours since studied → 0, so priority should drop
        assertTrue(t.getPriority() < priorityBefore);
    }

    @Test
    public void topic_priorityFormula_neverStudied() {
        Topic t = new Topic("Test Topic", "Test", Topic.DIFFICULTY_HARD);
        // Hard=3, never studied → 72h bonus → 3*10 + 72 = 102
        assertEquals(102, t.getPriority());
    }

    @Test
    public void topic_priorityFormula_easyNeverStudied() {
        Topic t = new Topic("Test Easy", "Test", Topic.DIFFICULTY_EASY);
        // Easy=1, never studied → 1*10 + 72 = 82
        assertEquals(82, t.getPriority());
    }

    @Test
    public void topic_timeSinceStudied_neverStudied() {
        Topic t = new Topic("Geography", "Social", Topic.DIFFICULTY_EASY);
        assertEquals("Not yet studied", t.getTimeSinceStudied());
    }

    // ─── TopicManager Tests ───────────────────────────────────────────────────

    @Test
    public void topicManager_isSingleton() {
        TopicManager a = TopicManager.getInstance();
        TopicManager b = TopicManager.getInstance();
        assertSame(a, b);
    }

    @Test
    public void topicManager_initialCount_isSeeded() {
        // Seed adds 5 topics
        assertTrue(TopicManager.getInstance().getCount() >= 5);
    }

    @Test
    public void topicManager_addTopic_increasesCount() {
        TopicManager mgr = TopicManager.getInstance();
        int before = mgr.getCount();
        mgr.addTopic(new Topic("New Test Topic XYZ", "Test", Topic.DIFFICULTY_EASY));
        assertEquals(before + 1, mgr.getCount());
    }

    @Test
    public void topicManager_addDuplicate_returnsFalse() {
        TopicManager mgr = TopicManager.getInstance();
        // "Data Structures" is already seeded
        boolean result = mgr.addTopic(new Topic("Data Structures", "CS", Topic.DIFFICULTY_HARD));
        assertFalse(result);
    }

    @Test
    public void topicManager_deleteTopic_decreasesCount() {
        TopicManager mgr = TopicManager.getInstance();
        // Add a unique topic then delete it
        Topic t = new Topic("DeleteMeTestTopic", "Test", Topic.DIFFICULTY_EASY);
        mgr.addTopic(t);
        int before = mgr.getCount();
        boolean deleted = mgr.deleteTopic(t.getId());
        assertTrue(deleted);
        assertEquals(before - 1, mgr.getCount());
    }

    @Test
    public void topicManager_deleteNonExistent_returnsFalse() {
        boolean result = TopicManager.getInstance().deleteTopic(-999);
        assertFalse(result);
    }

    @Test
    public void topicManager_search_findsMatchingName() {
        TopicManager mgr = TopicManager.getInstance();
        // "Data Structures" is in seed data
        assertFalse(mgr.search("Data").isEmpty());
    }

    @Test
    public void topicManager_search_findsMatchingSubject() {
        TopicManager mgr = TopicManager.getInstance();
        // "SQL Basics" has subject "Database"
        assertFalse(mgr.search("Database").isEmpty());
    }

    @Test
    public void topicManager_search_emptyQueryReturnsAll() {
        TopicManager mgr = TopicManager.getInstance();
        // Empty string → all topics
        assertEquals(mgr.getCount(), mgr.search("").size());
    }

    @Test
    public void topicManager_search_noMatch_returnsEmpty() {
        assertTrue(TopicManager.getInstance().search("ZZZNOTEXIST999").isEmpty());
    }

    @Test
    public void topicManager_getRecommendedTopic_notNull() {
        assertNotNull(TopicManager.getInstance().getRecommendedTopic());
    }

    @Test
    public void topicManager_sortedByPriority_descendingOrder() {
        java.util.ArrayList<Topic> sorted =
                TopicManager.getInstance().getTopicsSortedByPriority();
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(sorted.get(i).getPriority() >= sorted.get(i + 1).getPriority());
        }
    }

    @Test
    public void topicManager_markStudied_updatesCorrectTopic() {
        TopicManager mgr = TopicManager.getInstance();
        Topic t = new Topic("MarkStudiedTest", "Test", Topic.DIFFICULTY_MEDIUM);
        mgr.addTopic(t);
        boolean result = mgr.markStudied(t.getId());
        assertTrue(result);
        assertTrue(mgr.getTopicById(t.getId()).getLastStudiedTime() > 0);
    }

    @Test
    public void topicManager_countByDifficulty_correct() {
        TopicManager mgr = TopicManager.getInstance();
        // Seeded: 1 Easy (SQL Basics), 2 Medium (Newton, OOP), 2 Hard (DS, Calculus)
        // We only check >= counts since earlier test steps may have added more
        assertTrue(mgr.countByDifficulty(Topic.DIFFICULTY_EASY) >= 1);
        assertTrue(mgr.countByDifficulty(Topic.DIFFICULTY_MEDIUM) >= 2);
        assertTrue(mgr.countByDifficulty(Topic.DIFFICULTY_HARD) >= 2);
    }
}
