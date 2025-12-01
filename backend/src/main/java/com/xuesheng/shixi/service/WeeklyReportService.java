package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.entity.WeeklyReport;
import com.xuesheng.shixi.mapper.StudentMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.mapper.WeeklyReportMapper;
import com.xuesheng.shixi.vo.WeeklyReportVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 周报服务
 */
@Service
public class WeeklyReportService {
    
    @Autowired
    private WeeklyReportMapper weeklyReportMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 创建周报
     */
    @Transactional(rollbackFor = Exception.class)
    public void createReport(WeeklyReport report) {
        weeklyReportMapper.insert(report);
    }
    
    /**
     * 更新周报
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateReport(WeeklyReport report) {
        LambdaUpdateWrapper<WeeklyReport> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WeeklyReport::getId, report.getId());
        
        // 只更新非空字段
        if (report.getTitle() != null) {
            updateWrapper.set(WeeklyReport::getTitle, report.getTitle());
        }
        if (report.getWorkContent() != null) {
            updateWrapper.set(WeeklyReport::getWorkContent, report.getWorkContent());
        }
        if (report.getGains() != null) {
            updateWrapper.set(WeeklyReport::getGains, report.getGains());
        }
        if (report.getProblems() != null) {
            updateWrapper.set(WeeklyReport::getProblems, report.getProblems());
        }
        if (report.getNextWeekPlan() != null) {
            updateWrapper.set(WeeklyReport::getNextWeekPlan, report.getNextWeekPlan());
        }
        if (report.getWeekStartDate() != null) {
            updateWrapper.set(WeeklyReport::getWeekStartDate, report.getWeekStartDate());
        }
        if (report.getWeekEndDate() != null) {
            updateWrapper.set(WeeklyReport::getWeekEndDate, report.getWeekEndDate());
        }
        if (report.getTeacherComment() != null) {
            updateWrapper.set(WeeklyReport::getTeacherComment, report.getTeacherComment());
        }
        if (report.getCompanyComment() != null) {
            updateWrapper.set(WeeklyReport::getCompanyComment, report.getCompanyComment());
        }
        
        weeklyReportMapper.update(null, updateWrapper);
    }
    
    /**
     * 企业负责人评论周报
     */
    @Transactional(rollbackFor = Exception.class)
    public void addCompanyComment(Long reportId, String comment) {
        WeeklyReport report = weeklyReportMapper.selectById(reportId);
        if (report != null) {
            report.setCompanyComment(comment);
            weeklyReportMapper.updateById(report);
        }
    }
    
    /**
     * 导师评论周报
     */
    @Transactional(rollbackFor = Exception.class)
    public void addTeacherComment(Long reportId, String comment) {
        WeeklyReport report = weeklyReportMapper.selectById(reportId);
        if (report != null) {
            report.setTeacherComment(comment);
            weeklyReportMapper.updateById(report);
        }
    }
    
    /**
     * 分页查询学生的周报
     */
    public PageResult<WeeklyReport> listReportsByStudent(Integer current, Integer size, Long studentId) {
        Page<WeeklyReport> page = new Page<>(current, size);
        LambdaQueryWrapper<WeeklyReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeeklyReport::getStudentId, studentId);
        wrapper.orderByDesc(WeeklyReport::getWeekStartDate);
        
        Page<WeeklyReport> result = weeklyReportMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }
    
    /**
     * 分页查询企业收到的周报
     */
    public PageResult<WeeklyReportVO> listReportsByCompany(Integer current, Integer size, Long companyId) {
        Page<WeeklyReport> page = new Page<>(current, size);
        LambdaQueryWrapper<WeeklyReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeeklyReport::getCompanyId, companyId);
        wrapper.orderByDesc(WeeklyReport::getWeekStartDate);
        
        Page<WeeklyReport> result = weeklyReportMapper.selectPage(page, wrapper);
        
        // 转换为WeeklyReportVO并填充学生姓名
        java.util.List<WeeklyReportVO> reportVOList = new java.util.ArrayList<>();
        for (WeeklyReport report : result.getRecords()) {
            WeeklyReportVO reportVO = new WeeklyReportVO();
            BeanUtils.copyProperties(report, reportVO);
            
            // 填充学生姓名
            if (report.getStudentId() != null) {
                Student student = studentMapper.selectById(report.getStudentId());
                if (student != null && student.getUserId() != null) {
                    User user = userMapper.selectById(student.getUserId());
                    if (user != null) {
                        reportVO.setStudentName(user.getRealName());
                    }
                }
            }
            
            reportVOList.add(reportVO);
        }
        
        return new PageResult<>(result.getTotal(), reportVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 删除周报
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(Long reportId) {
        weeklyReportMapper.deleteById(reportId);
    }
}

