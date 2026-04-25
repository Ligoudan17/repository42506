package com.patent.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "patents")
public class Patent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String patentNumber;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String claims;

    @Column(length = 100)
    private String applicant;

    @Column(length = 100)
    private String inventor;

    @Column(length = 50)
    private String patentType;

    @Column(length = 50)
    private String status;

    private LocalDate applicationDate;

    private LocalDate publicationDate;

    private LocalDate grantDate;

    @Column(length = 100)
    private String ipcNumber;

    @Column(length = 50)
    private String priorityNumber;

    private LocalDate priorityDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
