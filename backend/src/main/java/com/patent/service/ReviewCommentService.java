package com.patent.service;

import com.patent.dto.ReviewCommentDTO;
import com.patent.entity.ReviewComment;
import com.patent.entity.ReviewTask;
import com.patent.entity.User;
import com.patent.repository.ReviewCommentRepository;
import com.patent.repository.ReviewTaskRepository;
import com.patent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewCommentService {

    @Autowired
    private ReviewCommentRepository reviewCommentRepository;

    @Autowired
    private ReviewTaskRepository reviewTaskRepository;

    @Autowired
    private UserRepository userRepository;

    public ReviewCommentDTO getById(Long id) {
        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        return toReviewCommentDTO(comment);
    }

    @Transactional
    public ReviewCommentDTO create(ReviewCommentDTO dto, Long userId) {
        ReviewTask task = reviewTaskRepository.findById(dto.getReviewTaskId())
                .orElseThrow(() -> new RuntimeException("审查任务不存在"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        ReviewComment comment = new ReviewComment();
        comment.setReviewTask(task);
        comment.setUser(user);
        comment.setContent(dto.getContent());
        comment.setCommentType(dto.getCommentType());
        comment.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : true);

        if (dto.getParentId() != null) {
            ReviewComment parent = reviewCommentRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("父评论不存在"));
            comment.setParent(parent);
        }

        ReviewComment savedComment = reviewCommentRepository.save(comment);
        return toReviewCommentDTO(savedComment);
    }

    @Transactional
    public ReviewCommentDTO update(Long id, ReviewCommentDTO dto, Long userId) {
        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("只能修改自己的评论");
        }

        comment.setContent(dto.getContent());
        comment.setIsPublic(dto.getIsPublic());

        ReviewComment updatedComment = reviewCommentRepository.save(comment);
        return toReviewCommentDTO(updatedComment);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        ReviewComment comment = reviewCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }

        List<ReviewComment> replies = reviewCommentRepository.findByParentId(id);
        if (!replies.isEmpty()) {
            throw new RuntimeException("该评论有回复，无法删除");
        }

        reviewCommentRepository.deleteById(id);
    }

    public List<ReviewCommentDTO> getByTaskId(Long taskId) {
        List<ReviewComment> topLevelComments = reviewCommentRepository.findTopLevelCommentsByTaskId(taskId);
        return topLevelComments.stream()
                .map(this::toReviewCommentDTOWithReplies)
                .collect(Collectors.toList());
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
