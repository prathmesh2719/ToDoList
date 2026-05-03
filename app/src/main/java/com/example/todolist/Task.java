package com.example.todolist;



public class Task {
    private int id;
    private String title;
    private int priority;
    private String category;
    private long timestamp;
    private int isRecurring;
    private int isCompleted;

    // --- CONSTRUCTOR ---
    public Task(int id, String title, int priority, String category, long timestamp, int isRecurring, int isCompleted) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.category = category;
        this.timestamp = timestamp;
        this.isRecurring = isRecurring;
        this.isCompleted = isCompleted;
    }

    // --- GETTERS ---
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getIsRecurring() {
        return isRecurring;
    }

    public int getIsCompleted() {
        return isCompleted;
    }

    // --- SETTERS (ज्या व्हॅल्यूज बदलाव्या लागतात त्यांच्यासाठी) ---
    public void setCompleted(int completed) {
        isCompleted = completed;
    }

    public void setRecurring(int recurring) {
        isRecurring = recurring;
    }
}