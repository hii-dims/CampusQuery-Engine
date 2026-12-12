package com.university.knowledge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "course_code", length = 50)
    private String courseCode;

    @Column(name = "semester", length = 30)
    private String semester;

    @Column(name = "department", length = 100)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", length = 20)
    private DocumentVisibility visibility;

    protected Document() {
    }

    public Document(String fileName, String title, User uploadedBy) {
        this(fileName, title, uploadedBy,
                "GENERAL", "ALL", "CSE", DocumentVisibility.PRIVATE);
    }

    public Document(
            String fileName,
            String title,
            User uploadedBy,
            String courseCode,
            String semester,
            String department) {

        this(fileName, title, uploadedBy,
                courseCode, semester, department,
                DocumentVisibility.PRIVATE);
    }

    public Document(
            String fileName,
            String title,
            User uploadedBy,
            String courseCode,
            String semester,
            String department,
            DocumentVisibility visibility) {

        this.fileName = fileName;
        this.title = title;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = LocalDateTime.now();
        this.courseCode = courseCode;
        this.semester = semester;
        this.department = department;
        this.visibility = visibility == null
                ? DocumentVisibility.PRIVATE
                : visibility;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getTitle() {
        return title;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getSemester() {
        return semester;
    }

    public String getDepartment() {
        return department;
    }

    public DocumentVisibility getVisibility() {
        return visibility;
    }
}
