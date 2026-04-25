package com.patent.controller;

import com.patent.common.PageResult;
import com.patent.common.Result;
import com.patent.dto.PatentDTO;
import com.patent.dto.PatentQueryDTO;
import com.patent.service.PatentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patents")
public class PatentController {

    @Autowired
    private PatentService patentService;

    @GetMapping("/{id}")
    public Result<PatentDTO> getById(@PathVariable Long id) {
        try {
            PatentDTO patent = patentService.getById(id);
            return Result.success(patent);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/number/{patentNumber}")
    public Result<PatentDTO> getByPatentNumber(@PathVariable String patentNumber) {
        try {
            PatentDTO patent = patentService.getByPatentNumber(patentNumber);
            return Result.success(patent);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<PatentDTO> create(@RequestBody PatentDTO patentDTO) {
        try {
            PatentDTO created = patentService.create(patentDTO);
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<PatentDTO> update(@PathVariable Long id, @RequestBody PatentDTO patentDTO) {
        try {
            PatentDTO updated = patentService.update(id, patentDTO);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            patentService.delete(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/query")
    public Result<PageResult<PatentDTO>> query(@RequestBody PatentQueryDTO queryDTO) {
        try {
            Page<PatentDTO> page = patentService.query(queryDTO);
            PageResult<PatentDTO> pageResult = PageResult.of(
                    page.getContent(),
                    page.getTotalElements(),
                    (long) page.getSize(),
                    (long) page.getNumber() + 1
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
