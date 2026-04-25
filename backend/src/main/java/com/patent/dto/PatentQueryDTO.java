package com.patent.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PatentQueryDTO {
    private String keyword;
    private String patentNumber;
    private String title;
    private String applicant;
    private String inventor;
    private String patentType;
    private String status;
    private String ipcNumber;
    private LocalDate applicationDateStart;
    private LocalDate applicationDateEnd;
    private Long assignedToId;

    private Integer page = 1;
    private Integer size = 10;
    private String sortBy = "createTime";
    private String sortOrder = "desc";
}
