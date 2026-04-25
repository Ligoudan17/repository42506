package com.patent.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PatentDTO {
    private Long id;
    private String patentNumber;
    private String title;
    private String summary;
    private String description;
    private String claims;
    private String applicant;
    private String inventor;
    private String patentType;
    private String status;
    private LocalDate applicationDate;
    private LocalDate publicationDate;
    private LocalDate grantDate;
    private String ipcNumber;
    private String priorityNumber;
    private LocalDate priorityDate;
    private Long assignedToId;
    private String assignedToName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
