package com.example.primerlabcompose.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.primerlabcompose.data.local.entity.SubTaskEntity;
import com.example.primerlabcompose.data.local.entity.TaskEntity;
import com.example.primerlabcompose.data.local.relation.TaskWithSubTasks;

import java.util.List;

import kotlinx.coroutines.flow.Flow;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY dueYear, dueMonth, dueDay, id")
    Flow<List<TaskEntity>> observeTasks();

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Flow<TaskWithSubTasks> observeTaskWithSubTasks(int taskId);

    @Query("SELECT COUNT(*) FROM tasks")
    int getTaskCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTasks(List<TaskEntity> tasks);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSubTasks(List<SubTaskEntity> subTasks);

    @Query(
            "UPDATE tasks SET isDone = CASE WHEN isDone = 1 THEN 0 ELSE 1 END, " +
            "isCompleted = CASE WHEN isCompleted = 1 THEN 0 ELSE 1 END, " +
            "status = CASE WHEN isCompleted = 1 THEN 'IN PROGRESS' ELSE 'COMPLETED' END " +
            "WHERE id = :taskId"
    )
    void toggleTask(int taskId);

    @Query(
            "UPDATE tasks SET isDone = 1, isCompleted = 1, status = 'COMPLETED' WHERE id = :taskId"
    )
    void markTaskCompleted(int taskId);

    @Query("UPDATE subtasks SET isDone = CASE WHEN isDone = 1 THEN 0 ELSE 1 END WHERE id = :subTaskId")
    void toggleSubTask(int subTaskId);

    @Query("SELECT COALESCE(MAX(id), 0) FROM subtasks")
    int getMaxSubTaskId();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSubTask(SubTaskEntity subTask);
}

