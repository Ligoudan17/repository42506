package com.patent.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewCommentDTO {
    private Long id;
    private Long reviewTaskId;
    private Long userId;
    private String userName;
    private Long parentId;
    private String content;
    private String commentType;
    private Boolean isPublic;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<ReviewCommentDTO> replies;
}
