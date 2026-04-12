package com.example.primerlabcompose.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "subtasks",
        foreignKeys = @ForeignKey(
                entity = TaskEntity.class,
                parentColumns = "id",
                childColumns = "taskId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index(value = {"taskId"})}
)
public class SubTaskEntity {
    @PrimaryKey
    public final int id;
    public final int taskId;
    public final String title;
    public final boolean isDone;

    public SubTaskEntity(int id, int taskId, String title, boolean isDone) {
        this.id = id;
        this.taskId = taskId;
        this.title = title;
        this.isDone = isDone;
    }
}

