package com.patent.service;

import com.patent.common.ErrorCode;
import com.patent.dto.ReviewTaskDTO;
import com.patent.entity.Patent;
import com.patent.entity.ReviewTask;
import com.patent.entity.User;
import com.patent.exception.BusinessException;
import com.patent.repository.PatentRepository;
import com.patent.repository.ReviewTaskRepository;
import com.patent.repository.UserRepository;
import com.patent.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ReviewTaskService {

    private static final int MAX_TASK_NAME_LENGTH = 200;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    @Autowired
    private ReviewTaskRepository reviewTaskRepository;

    @Autowired
    private PatentRepository patentRepository;

    @Autowired
    private UserRepository userRepository;

    public ReviewTaskDTO getById(Long id) {
        ValidationUtils.positive(id, "任务ID");
        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND));
        return toReviewTaskDTO(task);
    }

    @Transactional
    public ReviewTaskDTO create(ReviewTaskDTO dto, Long currentUserId) {
        validateReviewTaskDTO(dto, true);
        ValidationUtils.positive(currentUserId, "当前用户ID");

        if (!patentRepository.existsById(dto.getPatentId())) {
            throw new BusinessException(ErrorCode.PATENT_NOT_FOUND);
        }
        Patent patent = patentRepository.getReferenceById(dto.getPatentId());

        if (!userRepository.existsById(currentUserId)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        User assignedBy = userRepository.getReferenceById(currentUserId);

        ReviewTask task = new ReviewTask();
        task.setPatent(patent);
        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setAssignedBy(assignedBy);
        task.setStatus("PENDING");
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 2);
        task.setDeadline(dto.getDeadline());

        if (dto.getAssignedToId() != null) {
            if (!userRepository.existsById(dto.getAssignedToId())) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            User assignedTo = userRepository.getReferenceById(dto.getAssignedToId());
            task.setAssignedTo(assignedTo);
        }

        ReviewTask savedTask = reviewTaskRepository.save(task);
        log.info("创建审查任务成功: taskId={}, patentId={}", savedTask.getId(), dto.getPatentId());
        return toReviewTaskDTO(savedTask);
    }

    @Transactional
    public ReviewTaskDTO update(Long id, ReviewTaskDTO dto) {
        ValidationUtils.positive(id, "任务ID");
        validateReviewTaskDTO(dto, false);

        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND));

        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDeadline());

        if (StringUtils.hasText(dto.getStatus())) {
            task.setStatus(dto.getStatus());
        }

        if (dto.getAssignedToId() != null) {
            if (!userRepository.existsById(dto.getAssignedToId())) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            User assignedTo = userRepository.getReferenceById(dto.getAssignedToId());
            task.setAssignedTo(assignedTo);
        }

        ReviewTask updatedTask = reviewTaskRepository.save(task);
        log.info("更新审查任务成功: taskId={}", updatedTask.getId());
        return toReviewTaskDTO(updatedTask);
    }

    @Transactional
    public void delete(Long id) {
        ValidationUtils.positive(id, "任务ID");
        if (!reviewTaskRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND);
        }
        reviewTaskRepository.deleteById(id);
        log.info("删除审查任务成功: taskId={}", id);
    }

    @Transactional
    public ReviewTaskDTO startTask(Long id, Long userId) {
        ValidationUtils.positive(id, "任务ID");
        ValidationUtils.positive(userId, "用户ID");

        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND));

        if (!"PENDING".equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_STATUS_INVALID, "只有待处理的任务才能开始");
        }

        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_NOT_ASSIGNED);
        }

        task.setStatus("IN_PROGRESS");
        task.setStartTime(LocalDateTime.now());
        ReviewTask updatedTask = reviewTaskRepository.save(task);
        log.info("开始审查任务: taskId={}, userId={}", id, userId);
        return toReviewTaskDTO(updatedTask);
    }

    @Transactional
    public ReviewTaskDTO completeTask(Long id, Long userId) {
        ValidationUtils.positive(id, "任务ID");
        ValidationUtils.positive(userId, "用户ID");

        ReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND));

        if (!"IN_PROGRESS".equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_STATUS_INVALID, "只有进行中的任务才能完成");
        }

        if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_NOT_ASSIGNED);
        }

        task.setStatus("COMPLETED");
        task.setCompleteTime(LocalDateTime.now());
        ReviewTask updatedTask = reviewTaskRepository.save(task);
        log.info("完成审查任务: taskId={}, userId={}", id, userId);
        return toReviewTaskDTO(updatedTask);
    }

    public Page<ReviewTaskDTO> getAssignedToMe(Long userId, Integer page, Integer size) {
        ValidationUtils.positive(userId, "用户ID");
        validatePageParams(page, size);

        Pageable pageable = PageRequest.of(page - 1, Math.max(1, Math.min(100, size)), 
                Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByAssignedToId(userId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> getAssignedByMe(Long userId, Integer page, Integer size) {
        ValidationUtils.positive(userId, "用户ID");
        validatePageParams(page, size);

        Pageable pageable = PageRequest.of(page - 1, Math.max(1, Math.min(100, size)), 
                Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByAssignedById(userId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> getByPatentId(Long patentId, Integer page, Integer size) {
        ValidationUtils.positive(patentId, "专利ID");
        validatePageParams(page, size);

        Pageable pageable = PageRequest.of(page - 1, Math.max(1, Math.min(100, size)), 
                Sort.by("createTime").descending());
        Page<ReviewTask> taskPage = reviewTaskRepository.findByPatentId(patentId, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    public Page<ReviewTaskDTO> query(ReviewTaskQuery query) {
        if (query == null) {
            query = new ReviewTaskQuery();
        }
        validatePageParams(query.getPage(), query.getSize());

        Pageable pageable = PageRequest.of(
                query.getPage() - 1,
                Math.max(1, Math.min(100, query.getSize())),
                Sort.by("createTime").descending()
        );

        Specification<ReviewTask> spec = buildSpecification(query);
        Page<ReviewTask> taskPage = reviewTaskRepository.findAll(spec, pageable);
        return taskPage.map(this::toReviewTaskDTO);
    }

    private void validateReviewTaskDTO(ReviewTaskDTO dto, boolean isCreate) {
        if (isCreate) {
            ValidationUtils.positive(dto.getPatentId(), "专利ID");
        }
        ValidationUtils.hasText(dto.getTaskName(), "任务名称不能为空");
        ValidationUtils.maxLength(dto.getTaskName(), MAX_TASK_NAME_LENGTH, "任务名称");
        ValidationUtils.maxLength(dto.getDescription(), MAX_DESCRIPTION_LENGTH, "任务描述");

        if (dto.getPriority() != null && (dto.getPriority() < 1 || dto.getPriority() > 3)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优先级只能是1(高)、2(中)、3(低)");
        }

        if (dto.getAssignedToId() != null && dto.getAssignedToId() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分配的用户ID必须是正整数");
        }
    }

    private void validatePageParams(Integer page, Integer size) {
        if (page == null || page <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "页码必须大于0");
        }
        if (size == null || size <= 0 || size > 100) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "每页条数必须在1-100之间");
        }
    }

    private Specification<ReviewTask> buildSpecification(ReviewTaskQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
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
