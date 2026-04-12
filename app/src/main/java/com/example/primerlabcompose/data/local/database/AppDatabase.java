package com.example.primerlabcompose.data.local.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.primerlabcompose.data.local.dao.TaskDao;
import com.example.primerlabcompose.data.local.entity.SubTaskEntity;
import com.example.primerlabcompose.data.local.entity.TaskEntity;

@Database(
        entities = {TaskEntity.class, SubTaskEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract TaskDao taskDao();
}

