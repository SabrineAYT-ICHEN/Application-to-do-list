package com.estn.todolist.models;

public class Task {
    private String id;
    private String title;
    private Boolean isCompleted;
    private String userId;

    // Constructeur vide requis pour Firestore
    public Task() {
    }

    // Constructeur avec paramètres
    public Task(String title, Boolean isCompleted, String userId) {
        this.title = title;
        this.isCompleted = isCompleted;
        this.userId = userId;
    }

    // Getters et Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
