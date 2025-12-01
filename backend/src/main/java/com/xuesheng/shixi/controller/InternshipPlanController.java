package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.InternshipPlan;
import com.xuesheng.shixi.service.InternshipPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 实习计划控制器
 */
@RestController
@RequestMapping("/internship-plans")
public class InternshipPlanController {
    
    @Autowired
    private InternshipPlanService internshipPlanService;
    
    /**
     * 创建实习计划（导师）
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> createPlan(@RequestBody InternshipPlan plan) {
        try {
            internshipPlanService.createPlan(plan);
            return Result.success("实习计划创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新实习计划
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<Void> updatePlan(@PathVariable Long id, @RequestBody InternshipPlan plan) {
        try {
            plan.setId(id);
            internshipPlanService.updatePlan(plan);
            return Result.success("实习计划更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新计划进度
     */
    @PutMapping("/{id}/progress")
    public Result<Void> updateProgress(@PathVariable Long id,
                                        @RequestParam Integer progress,
                                        @RequestParam(required = false) Integer status) {
        try {
            internshipPlanService.updateProgress(id, progress, status);
            return Result.success("进度更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取学生的实习计划
     */
    @GetMapping("/student/{studentId}")
    public Result<List<InternshipPlan>> getPlansByStudent(@PathVariable Long studentId) {
        try {
            List<InternshipPlan> plans = internshipPlanService.getPlansByStudentId(studentId);
            return Result.success(plans);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取导师创建的实习计划（分页）
     */
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<PageResult<com.xuesheng.shixi.vo.InternshipPlanVO>> getPlansByTeacher(@PathVariable Long teacherId,
                                                                  @RequestParam(defaultValue = "1") Integer current,
                                                                  @RequestParam(defaultValue = "10") Integer size) {
        try {
            PageResult<com.xuesheng.shixi.vo.InternshipPlanVO> plans = internshipPlanService.getPlansByTeacherId(teacherId, current, size);
            return Result.success(plans);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除实习计划
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<Void> deletePlan(@PathVariable Long id) {
        try {
            internshipPlanService.deletePlan(id);
            return Result.success("实习计划已删除");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

