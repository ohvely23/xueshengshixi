package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.WeeklyReport;
import com.xuesheng.shixi.service.StudentService;
import com.xuesheng.shixi.service.WeeklyReportService;
import com.xuesheng.shixi.vo.WeeklyReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 周报控制器
 */
@RestController
@RequestMapping("/weekly-reports")
public class WeeklyReportController {
    
    @Autowired
    private WeeklyReportService weeklyReportService;
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 创建周报（学生）
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @OperationLog(module = "周报管理", operationType = "提交周报", description = "学生提交实习周报")
    public Result<Void> createReport(@RequestBody WeeklyReport report, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            // 获取学生信息
            Student student = studentService.getStudentByUserId(userId);
            if (student == null) {
                return Result.error("学生信息不存在");
            }
            
            report.setStudentId(student.getId());
            
            weeklyReportService.createReport(report);
            return Result.success("周报提交成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新周报
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Void> updateReport(@PathVariable Long id, @RequestBody WeeklyReport report, HttpServletRequest request) {
        try {
            report.setId(id);
            // 不允许修改学生ID和企业ID
            report.setStudentId(null);
            report.setCompanyId(null);
            weeklyReportService.updateReport(report);
            return Result.success("周报更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 企业负责人评论周报
     */
    @PostMapping("/{id}/company-comment")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<Void> addCompanyComment(@PathVariable Long id, @RequestParam String comment) {
        try {
            weeklyReportService.addCompanyComment(id, comment);
            return Result.success("评论成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 导师评论周报
     */
    @PostMapping("/{id}/teacher-comment")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> addTeacherComment(@PathVariable Long id, @RequestParam String comment) {
        try {
            weeklyReportService.addTeacherComment(id, comment);
            return Result.success("评论成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询学生的周报
     */
    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public Result<PageResult<WeeklyReport>> listReportsByStudent(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long studentId,
            HttpServletRequest request) {
        try {
            // 如果没有传studentId，从当前登录用户获取
            if (studentId == null) {
                Long userId = (Long) request.getAttribute("userId");
                Student student = studentService.getStudentByUserId(userId);
                if (student == null) {
                    return Result.error("学生信息不存在");
                }
                studentId = student.getId();
            }
            
            PageResult<WeeklyReport> result = weeklyReportService.listReportsByStudent(current, size, studentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询企业收到的周报
     */
    @GetMapping("/company")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<PageResult<WeeklyReportVO>> listReportsByCompany(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long companyId) {
        try {
            PageResult<WeeklyReportVO> result = weeklyReportService.listReportsByCompany(current, size, companyId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除周报
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public Result<Void> deleteReport(@PathVariable Long id) {
        try {
            weeklyReportService.deleteReport(id);
            return Result.success("周报已删除");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

