package com.example.project;

/**
 * Task model class representing an academic task / assignment / exam.
 */
public class Task {

    private long id;
    private String title;
    private String courseCode;
    private String dueDate;
    private String priority;   // "High", "Medium", "Low"
    private String notes;

    // ------------------------------------------------------------------ //
    //  Constructors
    // ------------------------------------------------------------------ //

    public Task() {}

    public Task(long id, String title, String courseCode,
                String dueDate, String priority, String notes) {
        this.id         = id;
        this.title      = title;
        this.courseCode = courseCode;
        this.dueDate    = dueDate;
        this.priority   = priority;
        this.notes      = notes;
    }

    // ------------------------------------------------------------------ //
    //  Getters & Setters
    // ------------------------------------------------------------------ //

    public long getId()                  { return id; }
    public void setId(long id)           { this.id = id; }

    public String getTitle()             { return title; }
    public void   setTitle(String t)     { this.title = t; }

    public String getCourseCode()        { return courseCode; }
    public void   setCourseCode(String c){ this.courseCode = c; }

    public String getDueDate()           { return dueDate; }
    public void   setDueDate(String d)   { this.dueDate = d; }

    public String getPriority()          { return priority; }
    public void   setPriority(String p)  { this.priority = p; }

    public String getNotes()             { return notes; }
    public void   setNotes(String n)     { this.notes = n; }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', course='" + courseCode + "'}";
    }
}
