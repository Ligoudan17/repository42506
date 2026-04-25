package com.patent.service;

import com.patent.dto.ReviewTaskDTO;
import com.patent.entity.Patent;
import com.patent.entity.ReviewTask;
import com.patent.entity.User;
import com.patent.repository.PatentRepository;
import com.patent.repository.ReviewTaskRepository;
import com.patent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewTaskService {

    @Autowired
    private ReviewTaskRepository reviewTaskRepository;

    @Autowired
    private PatentRepository patentRepository;

    @Autowired
    private UserRepository userRepository;

    public ReviewTaskDTO getById(Long id) {
        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("审查任务不存在"));
        return toReviewTaskDTO(task);
    }

    @Transactional
    public ReviewTaskDTO create(ReviewTaskDTO dto, Long currentUserId) {
        Patent patent = patentRepository.findById(dto.getPatentId())
                .orElseThrow(() -> new RuntimeException("专利不存在"));

        User assignedBy = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("分配人不存在"));

        ReviewTask task = new ReviewTask();
        task.setPatent(patent);
        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setAssignedBy(assignedBy);
        task.setStatus("PENDING");
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 2);
        task.setDeadline(dto.getDeadline());

        if (dto.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("被分配人不存在"));
            task.setAssignedTo(assignedTo);
        }

        ReviewTask savedTask = reviewTaskRepository.save(task);
        return toReviewTaskDTO(savedTask);
    }

    @Transactional
    public ReviewTaskDTO update(Long id, ReviewTaskDTO dto) {
        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("审查任务不存在"));

        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDeadline());
        task.setStatus(dto.getStatus());

        if (dto.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("被分配人不存在"));
            task.setAssignedTo(assignedTo);
        }

        ReviewTask updatedTask = reviewTaskRepository.save(task);
        return toReviewTaskDTO(updatedTask);
    }

    @Transactional
    public void delete(Long id) {
        if (!reviewTaskRepository.existsById(id)) {
            throw new RuntimeException("审查任务不存在");
        }
        reviewTaskRepository.deleteById(id);
    }

    @Transactional
    public ReviewTaskDTO startTask(Long id, Long userId) {
        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("审查任务不存在"));

        if (!"PENDING".equals(task.getStatus())) {
            throw new RuntimeException("只有待处理的任务才能开始");
        }

        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(userId)) {
            throw new RuntimeException("您不是此任务的负责人");
        }

        task.setStatus("IN_PROGRESS");
        task.setStartTime(java.time.LocalDateTime.now());
        ReviewTask updatedTask = reviewTaskRepository.save(task);
        return toReviewTaskDTO(updatedTask);
    }

    @Transactional
    public ReviewTaskDTO completeTask(Long id, Long userId) {
        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("审查任务不存在"));

        if (!"IN_PROGRESS".equals(task.getStatus())) {
            throw new RuntimeException("只有进行中的任务才能完成");
        }

        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(userId)) {
            throw new RuntimeException("您不是此任务的负责人");
        }

        task.setStatus("COMPLETED");
        task.setCompleteTime(java.time.LocalDateTime.now());
        ReviewTask updatedTask = reviewTaskRepository.save(task);
        return toReviewTaskDTO(updatedTask);
    }

    public Page<ReviewTaskDTO> getAssignedToMe(Long userId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, Math.max(1, size), Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByAssignedToId(userId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> getAssignedByMe(Long userId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, Math.max(1, size), Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByAssignedById(userId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> getByPatentId(Long patentId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, Math.max(1, size), Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByPatentId(patentId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> query(ReviewTaskQuery query) {
        Pageable pageable = PageRequest.of(
                query.getPage() - 1,
                Math.max(1, query.getSize()),
                Sort.by("createTime").descending()
        );

        Specification<ReviewTask> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query.getPatentId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("patent").get("id"), query.getPatentId()));
            }

            if (query.getAssignedToId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("assignedTo").get("id"), query.getAssignedToId()));
            }

            if (query.getAssignedById() != null) {
                predicates.add(criteriaBuilder.equal(root.get("assignedBy").get("id"), query.getAssignedById()));
            }

            if (StringUtils.hasText(query.getStatus())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), query.getStatus()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<ReviewTask> taskPage = reviewTaskRepository.findAll(spec, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    private ReviewTaskDTO toReviewTaskDTO(ReviewTask task) {
        ReviewTaskDTO dto = new ReviewTaskDTO();
        dto.setId(task.getId());
        dto.setTaskName(task.getTaskName());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDeadline(task.getDeadline());
        dto.setStartTime(task.getStartTime());
        dto.setCompleteTime(task.getCompleteTime());
        dto.setCreateTime(task.getCreateTime());
        dto.setUpdateTime(task.getUpdateTime());

        if (task.getPatent() != null) {
            dto.setPatentId(task.getPatent().getId());
            dto.setPatentNumber(task.getPatent().getPatentNumber());
            dto.setPatentTitle(task.getPatent().getTitle());
        }

        if (task.getAssignedBy() != null) {
            dto.setAssignedById(task.getAssignedBy().getId());
            dto.setAssignedByName(task.getAssignedBy().getRealName());
        }

        if (task.getAssignedTo() != null) {
            dto.setAssignedToId(task.getAssignedTo().getId());
            dto.setAssignedToName(task.getAssignedTo().getRealName());
        }

        return dto;
    }

    @lombok.Data
    public static class ReviewTaskQuery {
        private Long patentId;
        private Long assignedToId;
        private Long assignedById;
        private String status;
        private Integer page = 1;
        private Integer size = 10;
    }
}
