package com.patent.controller;

import com.patent.common.Result;
import com.patent.dto.ReviewCommentDTO;
import com.patent.service.ReviewCommentService;
import com.patent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/review-comments")
public class ReviewCommentController {

    @Autowired
    private ReviewCommentService reviewCommentService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/{id}")
    public Result<ReviewCommentDTO> getById(@PathVariable Long id) {
        try {
            ReviewCommentDTO comment = reviewCommentService.getById(id);
            return Result.success(comment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<ReviewCommentDTO> create(@RequestBody ReviewCommentDTO dto, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ReviewCommentDTO created = reviewCommentService.create(dto, userId);
            return Result.success("评论创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<ReviewCommentDTO> update(
            @PathVariable Long id,
            @RequestBody ReviewCommentDTO dto,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ReviewCommentDTO updated = reviewCommentService.update(id, dto, userId);
            return Result.success("评论更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            reviewCommentService.delete(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/task/{taskId}")
    public Result<List<ReviewCommentDTO>> getByTaskId(@PathVariable Long taskId) {
        try {
            List<ReviewCommentDTO> comments = reviewCommentService.getByTaskId(taskId);
            return Result.success(comments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            return jwtUtil.getUserIdFromToken(token);
        }
        throw new RuntimeException("无法获取当前用户信息");
    }
}
