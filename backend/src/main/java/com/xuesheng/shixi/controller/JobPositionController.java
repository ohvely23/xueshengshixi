package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.JobPosition;
import com.xuesheng.shixi.service.JobPositionService;
import com.xuesheng.shixi.vo.JobPositionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 岗位控制器
 */
@RestController
@RequestMapping("/positions")
public class JobPositionController {
    
    @Autowired
    private JobPositionService jobPositionService;
    
    /**
     * 发布岗位
     */
    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public Result<Void> createPosition(@RequestBody JobPosition position) {
        try {
            jobPositionService.createPosition(position);
            return Result.success("岗位发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新岗位
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    public Result<Void> updatePosition(@PathVariable Long id, @RequestBody JobPosition position) {
        try {
            position.setId(id);
            jobPositionService.updatePosition(position);
            return Result.success("岗位更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新岗位状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<Void> updatePositionStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            jobPositionService.updatePositionStatus(id, status);
            return Result.success("岗位状态更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除岗位（下架）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    public Result<Void> deletePosition(@PathVariable Long id) {
        try {
            jobPositionService.deletePosition(id);
            return Result.success("岗位已下架");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取岗位详情
     */
    @GetMapping("/{id}")
    public Result<JobPosition> getPositionById(@PathVariable Long id) {
        try {
            JobPosition position = jobPositionService.getPositionById(id);
            return Result.success(position);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询岗位
     */
    @GetMapping
    public Result<PageResult<JobPositionVO>> listPositions(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<JobPositionVO> result = jobPositionService.listPositions(current, size, companyId, keyword, status);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

