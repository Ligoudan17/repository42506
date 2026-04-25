package com.patent.service;

import com.patent.common.ErrorCode;
import com.patent.dto.ReviewCommentDTO;
import com.patent.entity.ReviewComment;
import com.patent.entity.ReviewTask;
import com.patent.entity.User;
import com.patent.exception.BusinessException;
import com.patent.repository.ReviewCommentRepository;
import com.patent.repository.ReviewTaskRepository;
import com.patent.repository.UserRepository;
import com.patent.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReviewCommentService {

    private static final int MAX_CONTENT_LENGTH = 5000;
    private static final int MAX_COMMENT_TYPE_LENGTH = 50;

    @Autowired
    private ReviewCommentRepository reviewCommentRepository;

    @Autowired
    private ReviewTaskRepository reviewTaskRepository;

    @Autowired
    private UserRepository userRepository;

    public ReviewCommentDTO getById(Long id) {
        ValidationUtils.positive(id, "评论ID");
        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_FOUND));
        return toReviewCommentDTO(comment);
    }

    @Transactional
    public ReviewCommentDTO create(ReviewCommentDTO dto, Long userId) {
        validateReviewCommentDTO(dto);
        ValidationUtils.positive(userId, "用户ID");

        ValidationUtils.positive(dto.getReviewTaskId(), "任务ID");
        if (!reviewTaskRepository.existsById(dto.getReviewTaskId())) {
            throw new BusinessException(ErrorCode.REVIEW_TASK_NOT_FOUND);
        }
        ReviewTask task = reviewTaskRepository.getReferenceById(dto.getReviewTaskId());

        if (!userRepository.existsById(userId)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userRepository.getReferenceById(userId);

        ReviewComment comment = new ReviewComment();
        comment.setReviewTask(task);
        comment.setUser(user);
        comment.setContent(dto.getContent());
        comment.setCommentType(dto.getCommentType());
        comment.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : true);

        if (dto.getParentId() != null) {
            if (!reviewCommentRepository.existsById(dto.getParentId())) {
                throw new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_FOUND, "父评论不存在");
            }
            ReviewComment parent = reviewCommentRepository.getReferenceById(dto.getParentId());
            comment.setParent(parent);
        }

        ReviewComment savedComment = reviewCommentRepository.save(comment);
        log.info("创建评论成功: commentId={}, taskId={}, userId={}", 
                savedComment.getId(), dto.getReviewTaskId(), userId);
        return toReviewCommentDTO(savedComment);
    }

    @Transactional
    public ReviewCommentDTO update(Long id, ReviewCommentDTO dto, Long userId) {
        ValidationUtils.positive(id, "评论ID");
        ValidationUtils.positive(userId, "用户ID");
        ValidationUtils.hasText(dto.getContent(), "评论内容不能为空");
        ValidationUtils.maxLength(dto.getContent(), MAX_CONTENT_LENGTH, "评论内容");

        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_FOUND));

        if (!comment.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_OWNER);
        }

        comment.setContent(dto.getContent());
        if (dto.getIsPublic() != null) {
            comment.setIsPublic(dto.getIsPublic());
        }

        ReviewComment updatedComment = reviewCommentRepository.save(comment);
        log.info("更新评论成功: commentId={}, userId={}", id, userId);
        return toReviewCommentDTO(updatedComment);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        ValidationUtils.positive(id, "评论ID");
        ValidationUtils.positive(userId, "用户ID");

        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_FOUND));

        if (!comment.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.REVIEW_COMMENT_NOT_OWNER);
        }

        List<ReviewComment> replies = reviewCommentRepository.findByParentId(id);
        if (!replies.isEmpty()) {
            throw new BusinessException(ErrorCode.REVIEW_COMMENT_HAS_REPLIES);
        }

        reviewCommentRepository.deleteById(id);
        log.info("删除评论成功: commentId={}, userId={}", id, userId);
    }

    public List<ReviewCommentDTO> getByTaskId(Long taskId) {
        ValidationUtils.positive(taskId, "任务ID");

        List<ReviewComment> topLevelComments = reviewCommentRepository.findTopLevelCommentsByTaskId(taskId);
        return topLevelComments.stream()
                .map(this::toReviewCommentDTOWithReplies)
                .collect(Collectors.toList());
    }

    private void validateReviewCommentDTO(ReviewCommentDTO dto) {
        ValidationUtils.hasText(dto.getContent(), "评论内容不能为空");
        ValidationUtils.maxLength(dto.getContent(), MAX_CONTENT_LENGTH, "评论内容");
        ValidationUtils.maxLength(dto.getCommentType(), MAX_COMMENT_TYPE_LENGTH, "评论类型");

        if (dto.getParentId() != null && dto.getParentId() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "父评论ID必须是正整数");
        }
    }

    private ReviewCommentDTO toReviewCommentDTO(ReviewComment comment) {
        ReviewCommentDTO dto = new ReviewCommentDTO();
        dto.setId(comment.getId());
        dto.setReviewTaskId(comment.getReviewTask().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setUserName(comment.getUser().getRealName());
        dto.setContent(comment.getContent());
        dto.setCommentType(comment.getCommentType());
        dto.setIsPublic(comment.getIsPublic());
        dto.setCreateTime(comment.getCreateTime());
        dto.setUpdateTime(comment.getUpdateTime());

        if (comment.getParent() != null) {
            dto.setParentId(comment.getParent().getId());
        }

        return dto;
    }

    private ReviewCommentDTO toReviewCommentDTOWithReplies(ReviewComment comment) {
        ReviewCommentDTO dto = toReviewCommentDTO(comment);

        List<ReviewComment> replies = reviewCommentRepository.findRepliesByParentId(comment.getId());
        if (!replies.isEmpty()) {
            dto.setReplies(replies.stream()
                    .map(this::toReviewCommentDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}
