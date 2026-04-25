package com.patent.repository;

import com.patent.entity.ReviewComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewCommentRepository extends JpaRepository<ReviewComment, Long>, JpaSpecificationExecutor<ReviewComment> {

    Page<ReviewComment> findByReviewTaskId(Long reviewTaskId, Pageable pageable);

    List<ReviewComment> findByReviewTaskIdAndIsPublicTrue(Long reviewTaskId);

    @Query("SELECT rc FROM ReviewComment rc WHERE rc.reviewTask.id = :taskId AND rc.parent IS NULL ORDER BY rc.createTime DESC")
    List<ReviewComment> findTopLevelCommentsByTaskId(@Param("taskId") Long taskId);

    @Query("SELECT rc FROM ReviewComment rc WHERE rc.parent.id = :parentId ORDER BY rc.createTime ASC")
    List<ReviewComment> findRepliesByParentId(@Param("parentId") Long parentId);

    @Query("SELECT COUNT(rc) FROM ReviewComment rc WHERE rc.reviewTask.id = :taskId")
    Long countByReviewTaskId(@Param("taskId") Long taskId);

    List<ReviewComment> findByParentId(Long parentId);
}
