package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.Company;
import com.xuesheng.shixi.entity.JobApplication;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.service.JobApplicationService;
import com.xuesheng.shixi.service.StudentService;
import com.xuesheng.shixi.vo.JobApplicationDetailVO;
import com.xuesheng.shixi.vo.JobApplicationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 求职申请控制器
 */
@RestController
@RequestMapping("/applications")
public class JobApplicationController {
    
    @Autowired
    private JobApplicationService jobApplicationService;
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 提交求职申请
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @OperationLog(module = "求职申请", operationType = "提交申请", description = "学生提交求职申请")
    public Result<Void> submitApplication(@RequestBody JobApplication application, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Student student = studentService.getStudentByUserId(userId);
            if (student == null) {
                return Result.error("学生信息不存在");
            }
            
            application.setStudentId(student.getId());
            jobApplicationService.submitApplication(application);
            return Result.success("申请提交成功，已发送邮件通知企业");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新申请状态（企业负责人）
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('COMPANY') or hasRole('TEACHER')")
    @OperationLog(module = "应聘管理", operationType = "更新状态", description = "更新求职申请状态")
    public Result<Void> updateApplicationStatus(@PathVariable Long id,
                                                  @RequestParam Integer status,
                                                  @RequestParam(required = false) String feedback) {
        try {
            jobApplicationService.updateApplicationStatus(id, status, feedback);
            return Result.success("申请状态更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查看学生的申请列表
     */
    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public Result<PageResult<JobApplicationVO>> listApplicationsByStudent(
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
            
            PageResult<JobApplicationVO> result = jobApplicationService.listApplicationsByStudent(current, size, studentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查看企业收到的申请列表
     */
    @GetMapping("/company")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<PageResult<JobApplicationVO>> listApplicationsByCompany(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long companyId,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<JobApplicationVO> result = jobApplicationService.listApplicationsByCompany(current, size, companyId, status);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取申请详情
     */
    @GetMapping("/{id}")
    public Result<JobApplication> getApplicationById(@PathVariable Long id) {
        try {
            JobApplication application = jobApplicationService.getApplicationById(id);
            return Result.success(application);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取学生已被录用的企业列表（用于提交周报）
     */
    @GetMapping("/hired-companies")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<Company>> getHiredCompanies(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Student student = studentService.getStudentByUserId(userId);
            if (student == null) {
                return Result.error("学生信息不存在");
            }
            
            List<Company> companies = jobApplicationService.getHiredCompanies(student.getId());
            return Result.success(companies);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取申请详情（包含学生、导师、评价等完整信息）
     */
    @GetMapping("/{id}/detail")
    @PreAuthorize("hasRole('COMPANY') or hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<JobApplicationDetailVO> getApplicationDetail(@PathVariable Long id) {
        try {
            JobApplicationDetailVO detail = jobApplicationService.getApplicationDetail(id);
            return Result.success(detail);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取导师的学生申请列表
     */
    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<PageResult<JobApplicationVO>> listApplicationsByTeacher(
            @RequestParam Long teacherId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            PageResult<JobApplicationVO> result = jobApplicationService.listApplicationsByTeacher(teacherId, status, current, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

