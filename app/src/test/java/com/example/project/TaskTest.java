package com.example.project;

import org.junit.Test;

import static org.junit.Assert.*;

public class TaskTest {

    @Test
    public void testTaskDefaultConstructorAndSetters() {
        Task task = new Task();
        task.setId(101L);
        task.setTitle("Prepare Mobile App Presentation");
        task.setCourseCode("CS475");
        task.setDueDate("2026-12-01");
        task.setPriority("High");
        task.setNotes("Include architecture diagram and demo video.");

        assertEquals(101L, task.getId());
        assertEquals("Prepare Mobile App Presentation", task.getTitle());
        assertEquals("CS475", task.getCourseCode());
        assertEquals("2026-12-01", task.getDueDate());
        assertEquals("High", task.getPriority());
        assertEquals("Include architecture diagram and demo video.", task.getNotes());
    }

    @Test
    public void testTaskParameterizedConstructor() {
        Task task = new Task(202L, "Database Schema Review", "CS301",
                "2026-11-28", "Medium", "Review 3NF and BCNF normalization.");

        assertEquals(202L, task.getId());
        assertEquals("Database Schema Review", task.getTitle());
        assertEquals("CS301", task.getCourseCode());
        assertEquals("2026-11-28", task.getDueDate());
        assertEquals("Medium", task.getPriority());
        assertEquals("Review 3NF and BCNF normalization.", task.getNotes());
    }

    @Test
    public void testTaskToString() {
        Task task = new Task(1L, "Quiz 1", "MATH210", "2026-11-30", "Low", "No notes");
        String result = task.toString();
        assertTrue(result.contains("Quiz 1"));
        assertTrue(result.contains("MATH210"));
    }
}
