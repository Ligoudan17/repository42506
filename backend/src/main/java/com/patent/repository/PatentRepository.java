package com.patent.repository;

import com.patent.entity.Patent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatentRepository extends JpaRepository<Patent, Long>, JpaSpecificationExecutor<Patent> {

    Optional<Patent> findByPatentNumber(String patentNumber);

    boolean existsByPatentNumber(String patentNumber);

    Page<Patent> findByTitleContaining(String keyword, Pageable pageable);

    @Query("SELECT p FROM Patent p WHERE " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.summary) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.patentNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Patent> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Patent p WHERE p.assignedTo.id = :userId")
    Page<Patent> findByAssignedToId(@Param("userId") Long userId, Pageable pageable);
}
