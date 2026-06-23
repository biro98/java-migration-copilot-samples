package com.microsoft.migration.todo.repository;

import com.microsoft.migration.todo.model.TodoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<TodoItem, Long> {

    // Custom query methods
    List<TodoItem> findByCompleted(boolean completed);

    List<TodoItem> findByPriorityGreaterThanEqual(int priority);

    // PostgreSQL compatible LIKE query using standard string concatenation
    @Query(value = "SELECT * FROM todo_items WHERE title LIKE '%' || :keyword || '%' OR description LIKE '%' || :keyword || '%'",
           nativeQuery = true)
    List<TodoItem> findByKeyword(String keyword);

    // PostgreSQL compatible query using LIMIT instead of Oracle's ROWNUM
    @Query(value = "SELECT * FROM todo_items WHERE priority > :priority ORDER BY created_at DESC LIMIT :limit",
           nativeQuery = true)
    List<TodoItem> findTopPriorityTasks(int priority, int limit);
}
