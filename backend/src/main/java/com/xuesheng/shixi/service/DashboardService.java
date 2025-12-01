package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuesheng.shixi.entity.*;
import com.xuesheng.shixi.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 首页服务
 */
@Service
public class DashboardService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private CompanyMapper companyMapper;
    
    @Autowired
    private JobPositionMapper jobPositionMapper;
    
    @Autowired
    private JobApplicationMapper jobApplicationMapper;
    
    @Autowired
    private InternshipPlanMapper internshipPlanMapper;
    
    @Autowired
    private NewsMapper newsMapper;
    
    @Autowired
    private EvaluationMapper evaluationMapper;
    
    @Autowired
    private WeeklyReportMapper weeklyReportMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    /**
     * 获取首页统计数据
     */
    public Map<String, Object> getStatistics(Long userId, String roleCode) {
        Map<String, Object> result = new HashMap<>();
        
        switch (roleCode) {
            case "ADMIN":
                result = getAdminStatistics();
                break;
            case "STUDENT":
                result = getStudentStatistics(userId);
                break;
            case "TEACHER":
                result = getTeacherStatistics(userId);
                break;
            case "COMPANY":
                result = getCompanyStatistics(userId);
                break;
        }
        
        return result;
    }
    
    /**
     * 管理员统计数据
     */
    private Map<String, Object> getAdminStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户总数
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));
        stats.put("userCount", userCount);
        
        // 学生数
        Long studentCount = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getDeleted, 0));
        stats.put("studentCount", studentCount);
        
        // 企业数
        Long companyCount = companyMapper.selectCount(new LambdaQueryWrapper<Company>().eq(Company::getDeleted, 0));
        stats.put("companyCount", companyCount);
        
        // 岗位数
        Long positionCount = jobPositionMapper.selectCount(new LambdaQueryWrapper<JobPosition>().eq(JobPosition::getDeleted, 0));
        stats.put("positionCount", positionCount);
        
        return stats;
    }
    
    /**
     * 学生统计数据
     */
    private Map<String, Object> getStudentStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取学生ID
        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getUserId, userId);
        Student student = studentMapper.selectOne(studentWrapper);
        
        if (student != null) {
            Long studentId = student.getId();
            
            // 已投递（所有申请）
            Long appliedCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>().eq(JobApplication::getStudentId, studentId)
            );
            stats.put("appliedCount", appliedCount);
            
            // 面试通知
            Long interviewCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getStudentId, studentId)
                    .eq(JobApplication::getStatus, 2)
            );
            stats.put("interviewCount", interviewCount);
            
            // 已录用
            Long hiredCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getStudentId, studentId)
                    .eq(JobApplication::getStatus, 3)
            );
            stats.put("hiredCount", hiredCount);
            
            // 已拒绝
            Long rejectedCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getStudentId, studentId)
                    .eq(JobApplication::getStatus, 4)
            );
            stats.put("rejectedCount", rejectedCount);
        } else {
            stats.put("appliedCount", 0L);
            stats.put("interviewCount", 0L);
            stats.put("hiredCount", 0L);
            stats.put("rejectedCount", 0L);
        }
        
        return stats;
    }
    
    /**
     * 导师统计数据
     */
    private Map<String, Object> getTeacherStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取导师ID
        LambdaQueryWrapper<Teacher> teacherWrapper = new LambdaQueryWrapper<>();
        teacherWrapper.eq(Teacher::getUserId, userId);
        Teacher teacher = teacherMapper.selectOne(teacherWrapper);
        
        if (teacher != null) {
            Long teacherId = teacher.getId();
            
            // 学生数
            Long studentCount = studentMapper.selectCount(
                new LambdaQueryWrapper<Student>()
                    .eq(Student::getTeacherId, teacherId)
                    .eq(Student::getDeleted, 0)
            );
            stats.put("studentCount", studentCount);
            
            // 实习计划数
            Long planCount = internshipPlanMapper.selectCount(
                new LambdaQueryWrapper<InternshipPlan>()
                    .eq(InternshipPlan::getTeacherId, teacherId)
                    .eq(InternshipPlan::getDeleted, 0)
            );
            stats.put("planCount", planCount);
            
            // 发布新闻数
            Long newsCount = newsMapper.selectCount(
                new LambdaQueryWrapper<News>()
                    .eq(News::getPublisherId, userId)
                    .eq(News::getDeleted, 0)
            );
            stats.put("newsCount", newsCount);
            
            // 待评价数（导师对学生的评价，这里统计所有学生的评价数）
            Long evaluationCount = evaluationMapper.selectCount(
                new LambdaQueryWrapper<Evaluation>()
                    .eq(Evaluation::getEvaluatorId, userId)
                    .eq(Evaluation::getEvaluationType, 1)
            );
            stats.put("evaluationCount", evaluationCount);
        } else {
            stats.put("studentCount", 0L);
            stats.put("planCount", 0L);
            stats.put("newsCount", 0L);
            stats.put("evaluationCount", 0L);
        }
        
        return stats;
    }
    
    /**
     * 企业统计数据
     */
    private Map<String, Object> getCompanyStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取企业ID
        LambdaQueryWrapper<Company> companyWrapper = new LambdaQueryWrapper<>();
        companyWrapper.eq(Company::getUserId, userId);
        Company company = companyMapper.selectOne(companyWrapper);
        
        if (company != null) {
            Long companyId = company.getId();
            
            // 发布岗位数
            Long positionCount = jobPositionMapper.selectCount(
                new LambdaQueryWrapper<JobPosition>()
                    .eq(JobPosition::getCompanyId, companyId)
                    .eq(JobPosition::getDeleted, 0)
            );
            stats.put("positionCount", positionCount);
            
            // 收到简历数（所有申请）
            Long applicationCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getCompanyId, companyId)
            );
            stats.put("applicationCount", applicationCount);
            
            // 已录用数
            Long hiredCount = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getCompanyId, companyId)
                    .eq(JobApplication::getStatus, 3)
            );
            stats.put("hiredCount", hiredCount);
            
            // 在职学生数（已录用的学生）
            stats.put("workingCount", hiredCount);
        } else {
            stats.put("positionCount", 0L);
            stats.put("applicationCount", 0L);
            stats.put("hiredCount", 0L);
            stats.put("workingCount", 0L);
        }
        
        return stats;
    }
}

