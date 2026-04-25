package com.patent.repository;

import com.patent.entity.ReviewTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewTaskRepository extends JpaRepository<ReviewTask, Long>, JpaSpecificationExecutor<ReviewTask> {

    Page<ReviewTask> findByAssignedToId(Long userId, Pageable pageable);

    Page<ReviewTask> findByAssignedById(Long userId, Pageable pageable);

    Page<ReviewTask> findByPatentId(Long patentId, Pageable pageable);

    Page<ReviewTask> findByStatus(String status, Pageable pageable);

    @Query("SELECT rt FROM ReviewTask rt WHERE rt.assignedTo.id = :userId AND rt.status = :status")
    Page<ReviewTask> findByAssignedToIdAndStatus(@Param("userId") Long userId, @Param("status") String status, Pageable pageable);

    @Query("SELECT rt FROM ReviewTask rt WHERE rt.patent.id = :patentId AND rt.status = :status")
    List<ReviewTask> findByPatentIdAndStatus(@Param("patentId") Long patentId, @Param("status") String status);

    @Query("SELECT COUNT(rt) FROM ReviewTask rt WHERE rt.assignedTo.id = :userId AND rt.status IN :statuses")
    Long countByAssignedToIdAndStatusIn(@Param("userId") Long userId, @Param("statuses") List<String> statuses);
}
