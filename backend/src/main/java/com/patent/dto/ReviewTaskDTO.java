package com.patent.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewTaskDTO {
    private Long id;
    private Long patentId;
    private String patentNumber;
    private String patentTitle;
    private String taskName;
    private String description;
    private Long assignedById;
    private String assignedByName;
    private Long assignedToId;
    private String assignedToName;
    private String status;
    private Integer priority;
    private LocalDateTime deadline;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
