package com.patent.repository;

import com.patent.entity.PatentFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatentFileRepository extends JpaRepository<PatentFile, Long>, JpaSpecificationExecutor<PatentFile> {

    List<PatentFile> findByPatentId(Long patentId);

    List<PatentFile> findByReviewTaskId(Long reviewTaskId);

    List<PatentFile> findByCommentId(Long commentId);

    List<PatentFile> findByUploadedById(Long userId);
}
