# 📚 Smart Student Study Manager
### Android Application — Java Only

---

## 📌 Abstract
The **Smart Student Study Manager** is an Android application built entirely in **Java** that helps students organize, manage, and prioritize their study topics. It uses `ArrayList` as the core data structure, applies object-oriented principles, and implements a priority-scoring algorithm to recommend what to study next.

---

## 🏗️ Project Structure

```
SmartStudyManager/
├── app/
│   ├── build.gradle                          ← App-level Gradle config
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           ← Activity declarations
│       │   ├── java/com/example/smartstudymanager/
│       │   │   ├── Topic.java                ← Model class (OOP)
│       │   │   ├── TopicManager.java         ← Singleton data manager (ArrayList)
│       │   │   ├── TopicAdapter.java         ← Custom ArrayAdapter (ViewHolder)
│       │   │   ├── MainActivity.java         ← Dashboard / Home screen
│       │   │   ├── AddTopicActivity.java     ← Add topic form
│       │   │   ├── ViewTopicsActivity.java   ← List all topics
│       │   │   ├── SearchActivity.java       ← Real-time search
│       │   │   └── RecommendActivity.java    ← Priority recommendation
│       │   └── res/
│       │       ├── layout/
│       │       │   ├── activity_main.xml
│       │       │   ├── activity_add_topic.xml
│       │       │   ├── activity_view_topics.xml
│       │       │   ├── activity_search.xml
│       │       │   ├── activity_recommend.xml
│       │       │   └── list_item_topic.xml   ← Custom ListView row
│       │       └── values/
│       │           ├── colors.xml
│       │           ├── strings.xml
│       │           └── themes.xml
│       └── test/
│           └── java/com/example/smartstudymanager/
│               └── TopicManagerTest.java     ← 20 JUnit unit tests
├── build.gradle                              ← Project-level Gradle
├── settings.gradle
└── gradle.properties
```

---

## 📱 Screens (Activities)

| Screen | Class | Description |
|--------|-------|-------------|
| Dashboard | `MainActivity` | Stats overview + navigation to all features |
| Add Topic | `AddTopicActivity` | Form to add a topic (name, subject, difficulty) |
| View All | `ViewTopicsActivity` | ListView sorted by priority; long-press to act |
| Search | `SearchActivity` | Real-time filter by name or subject |
| Recommend | `RecommendActivity` | Shows top-priority topic with formula explanation |

---

## 🔑 Key Java Concepts Demonstrated

### 1. Object-Oriented Programming (OOP)
```java
// Topic.java — Encapsulation
public class Topic {
    private String name;
    private int    difficulty;
    private long   lastStudiedTime;
    // Getters, setters, and business methods
}
```

### 2. ArrayList (Core Data Structure)
```java
// TopicManager.java
private final ArrayList<Topic> topics = new ArrayList<>();

public boolean addTopic(Topic topic) { topics.add(topic); }
public boolean deleteTopic(int id)   { topics.remove(i); }
public ArrayList<Topic> search(String q) { /* loop + filter */ }
```

### 3. Singleton Design Pattern
```java
public class TopicManager {
    private static TopicManager instance;
    public static TopicManager getInstance() {
        if (instance == null) instance = new TopicManager();
        return instance;
    }
}
```

### 4. Priority Algorithm (Decision Logic)
```
Priority = (Difficulty × 10) + Hours Since Last Studied (max 72)

Example:
  Hard topic (3) never studied → 3×10 + 72 = 102  → Very High Priority
  Easy topic (1) studied 1h ago → 1×10 + 1  = 11  → Low Priority
```

### 5. Custom Adapter (ViewHolder Pattern)
```java
// TopicAdapter.java — efficient ListView rendering
public class TopicAdapter extends ArrayAdapter<Topic> {
    static class ViewHolder { TextView tvTopicName, tvSubject, ... }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Recycle views for performance
    }
}
```

---

## 🧪 Unit Tests

Located in `app/src/test/java/com/example/smartstudymanager/TopicManagerTest.java`

| Test | What it verifies |
|------|-----------------|
| `topic_difficultyLabel*` | Correct label for each difficulty level |
| `topic_neverStudied_*` | Correct "Never studied" formatting |
| `topic_markAsStudied_*` | Timestamp updated and priority recalculated |
| `topic_priorityFormula_*` | Priority score matches formula |
| `topicManager_isSingleton` | Only one instance exists |
| `topicManager_addTopic_*` | Count increments, duplicate rejected |
| `topicManager_deleteTopic_*` | Count decrements, ID not found returns false |
| `topicManager_search_*` | Name/subject match, empty query, no match |
| `topicManager_sortedByPriority` | Descending order verified |
| `topicManager_countByDifficulty` | Correct counts per difficulty |

Run tests:
```bash
./gradlew test
```

---

## 🛠️ How to Open in Android Studio

1. Open **Android Studio** (Hedgehog or later recommended)
2. Click **File → Open** → select the `SmartStudyManager` folder
3. Let Gradle sync complete
4. Connect an Android device or start an emulator (API 21+)
5. Click ▶ **Run**

---

## 📐 Priority Formula (Viva Explanation)

```
Priority Score = (Difficulty Level × 10) + Hours Since Last Studied

Where:
  Difficulty: Easy=1, Medium=2, Hard=3
  Hours capped at 72 (3 days)
  Never-studied topics treated as 72 hours

Score Ranges:
  ≥ 100  →  🔴 Very High Priority
  ≥ 60   →  🟠 High Priority
  ≥ 30   →  🟡 Medium Priority
  < 30   →  🟢 Low Priority
```

---

## 🎤 Viva Master Line

> *"This project demonstrates the use of ArrayList and object-oriented programming in Java to build a multi-screen Android application for managing and recommending study topics based on priority logic."*

---

## ⚙️ Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| `androidx.appcompat` | 1.6.1 | AppCompatActivity, ActionBar |
| `material` | 1.11.0 | MaterialButton, TextInputLayout, CardView |
| `constraintlayout` | 2.1.4 | Flexible XML layouts |
| `cardview` | 1.0.0 | Card UI elements |
| `junit` | 4.13.2 | Unit testing |

---

## ⚠️ Limitations
- Data is **in-memory only** — resets on app restart (no SQLite/Firebase)
- No user authentication

## 🚀 Future Scope
- SQLite / Room database for persistence
- Firebase cloud sync
- Push notification reminders
- Study session timer
- Performance analytics dashboard
