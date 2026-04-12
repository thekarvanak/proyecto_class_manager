package com.example.primerlabcompose.data.local.relation;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.primerlabcompose.data.local.entity.SubTaskEntity;
import com.example.primerlabcompose.data.local.entity.TaskEntity;

import java.util.List;

public class TaskWithSubTasks {
    @Embedded
    public TaskEntity task;

    @Relation(parentColumn = "id", entityColumn = "taskId")
    public List<SubTaskEntity> subTasks;
}

