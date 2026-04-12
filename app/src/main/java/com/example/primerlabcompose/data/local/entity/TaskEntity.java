package com.example.primerlabcompose.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {
    @PrimaryKey
    public final int id;
    public final String title;
    public final String priority;
    public final String subtitle;
    public final boolean isDone;
    public final String category;
    public final String schedule;
    public final int dueDay;
    public final int dueMonth;
    public final int dueYear;
    public final String notes;
    public final String status;
    public final boolean isCompleted;

    public TaskEntity(
            int id,
            String title,
            String priority,
            String subtitle,
            boolean isDone,
            String category,
            String schedule,
            int dueDay,
            int dueMonth,
            int dueYear,
            String notes,
            String status,
            boolean isCompleted
    ) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.subtitle = subtitle;
        this.isDone = isDone;
        this.category = category;
        this.schedule = schedule;
        this.dueDay = dueDay;
        this.dueMonth = dueMonth;
        this.dueYear = dueYear;
        this.notes = notes;
        this.status = status;
        this.isCompleted = isCompleted;
    }
}

