package com.patent.controller;

import com.patent.common.PageResult;
import com.patent.common.Result;
import com.patent.dto.ReviewTaskDTO;
import com.patent.service.ReviewTaskService;
import com.patent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/review-tasks")
public class ReviewTaskController {

    @Autowired
    private ReviewTaskService reviewTaskService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/{id}")
    public Result<ReviewTaskDTO> getById(@PathVariable Long id) {
        try {
            ReviewTaskDTO task = reviewTaskService.getById(id);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<ReviewTaskDTO> create(@RequestBody ReviewTaskDTO dto, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ReviewTaskDTO created = reviewTaskService.create(dto, userId);
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<ReviewTaskDTO> update(@PathVariable Long id, @RequestBody ReviewTaskDTO dto) {
        try {
            ReviewTaskDTO updated = reviewTaskService.update(id, dto);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            reviewTaskService.delete(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/start")
    public Result<ReviewTaskDTO> startTask(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ReviewTaskDTO task = reviewTaskService.startTask(id, userId);
            return Result.success("任务已开始", task);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public Result<ReviewTaskDTO> completeTask(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ReviewTaskDTO task = reviewTaskService.completeTask(id, userId);
            return Result.success("任务已完成", task);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/assigned-to-me")
    public Result<PageResult<ReviewTaskDTO>> getAssignedToMe(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Page<ReviewTaskDTO> taskPage = reviewTaskService.getAssignedToMe(userId, page, size);
            PageResult<ReviewTaskDTO> result = PageResult.of(
                    taskPage.getContent(),
                    taskPage.getTotalElements(),
                    (long) taskPage.getSize(),
                    (long) taskPage.getNumber() + 1
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/assigned-by-me")
    public Result<PageResult<ReviewTaskDTO>> getAssignedByMe(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Page<ReviewTaskDTO> taskPage = reviewTaskService.getAssignedByMe(userId, page, size);
            PageResult<ReviewTaskDTO> result = PageResult.of(
                    taskPage.getContent(),
                    taskPage.getTotalElements(),
                    (long) taskPage.getSize(),
                    (long) taskPage.getNumber() + 1
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/patent/{patentId}")
    public Result<PageResult<ReviewTaskDTO>> getByPatentId(
            @PathVariable Long patentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<ReviewTaskDTO> taskPage = reviewTaskService.getByPatentId(patentId, page, size);
            PageResult<ReviewTaskDTO> result = PageResult.of(
                    taskPage.getContent(),
                    taskPage.getTotalElements(),
                    (long) taskPage.getSize(),
                    (long) taskPage.getNumber() + 1
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/query")
    public Result<PageResult<ReviewTaskDTO>> query(@RequestBody ReviewTaskService.ReviewTaskQuery query) {
        try {
            Page<ReviewTaskDTO> taskPage = reviewTaskService.query(query);
            PageResult<ReviewTaskDTO> result = PageResult.of(
                    taskPage.getContent(),
                    taskPage.getTotalElements(),
                    (long) taskPage.getSize(),
                    (long) taskPage.getNumber() + 1
            );
            return Result.success(result);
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
