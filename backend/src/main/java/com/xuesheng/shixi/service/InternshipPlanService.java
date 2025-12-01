package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.InternshipPlan;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.Teacher;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.InternshipPlanMapper;
import com.xuesheng.shixi.mapper.StudentMapper;
import com.xuesheng.shixi.mapper.TeacherMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 实习计划服务
 */
@Service
public class InternshipPlanService {
    
    @Autowired
    private InternshipPlanMapper internshipPlanMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 创建实习计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPlan(InternshipPlan plan) {
        // 转换teacherId为teacher_info.id
        if (plan.getTeacherId() != null) {
            Long actualTeacherId = convertToTeacherInfoId(plan.getTeacherId());
            if (actualTeacherId == null) {
                throw new RuntimeException("导师不存在");
            }
            plan.setTeacherId(actualTeacherId);
        }
        
        // 检查该学生是否已有未结束的实习计划
        LambdaQueryWrapper<InternshipPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InternshipPlan::getStudentId, plan.getStudentId())
               .in(InternshipPlan::getStatus, 0, 1, 2, 3); // 未开始、进行中、超前、落后
        long count = internshipPlanMapper.selectCount(wrapper);
        
        if (count > 0) {
            throw new RuntimeException("该学生已有未结束的实习计划，一个学生只能同时有一个实习计划");
        }
        
        plan.setStatus(0); // 未开始
        plan.setProgress(0);
        internshipPlanMapper.insert(plan);
    }
    
    /**
     * 更新实习计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(InternshipPlan plan) {
        // 如果更新了teacherId，需要转换
        if (plan.getTeacherId() != null) {
            Long actualTeacherId = convertToTeacherInfoId(plan.getTeacherId());
            if (actualTeacherId == null) {
                throw new RuntimeException("导师不存在");
            }
            plan.setTeacherId(actualTeacherId);
        }
        
        internshipPlanMapper.updateById(plan);
    }
    
    /**
     * 更新计划进度
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long planId, Integer progress, Integer status) {
        InternshipPlan plan = internshipPlanMapper.selectById(planId);
        if (plan != null) {
            plan.setProgress(progress);
            if (status != null) {
                plan.setStatus(status);
            }
            internshipPlanMapper.updateById(plan);
        }
    }
    
    /**
     * 获取学生的实习计划
     */
    public List<InternshipPlan> getPlansByStudentId(Long studentId) {
        LambdaQueryWrapper<InternshipPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InternshipPlan::getStudentId, studentId);
        wrapper.orderByDesc(InternshipPlan::getCreateTime);
        return internshipPlanMapper.selectList(wrapper);
    }
    
    /**
     * 获取导师创建的实习计划（分页）
     * @param teacherId 可以是导师的用户ID或teacher_info.id，会自动识别转换
     */
    public PageResult<com.xuesheng.shixi.vo.InternshipPlanVO> getPlansByTeacherId(Long teacherId, Integer current, Integer size) {
        // 转换为teacher_info.id
        Long actualTeacherId = convertToTeacherInfoId(teacherId);
        if (actualTeacherId == null) {
            return new PageResult<>(0L, new java.util.ArrayList<>(), (long)current, (long)size);
        }
        
        Page<InternshipPlan> page = new Page<>(current, size);
        LambdaQueryWrapper<InternshipPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InternshipPlan::getTeacherId, actualTeacherId);
        wrapper.orderByDesc(InternshipPlan::getCreateTime);
        Page<InternshipPlan> result = internshipPlanMapper.selectPage(page, wrapper);
        
        // 转换为VO并填充学生姓名
        java.util.List<com.xuesheng.shixi.vo.InternshipPlanVO> voList = new java.util.ArrayList<>();
        for (InternshipPlan plan : result.getRecords()) {
            com.xuesheng.shixi.vo.InternshipPlanVO vo = new com.xuesheng.shixi.vo.InternshipPlanVO();
            org.springframework.beans.BeanUtils.copyProperties(plan, vo);
            
            // 填充学生姓名
            if (plan.getStudentId() != null) {
                Student student = studentMapper.selectById(plan.getStudentId());
                if (student != null && student.getUserId() != null) {
                    User user = userMapper.selectById(student.getUserId());
                    if (user != null) {
                        vo.setStudentName(user.getRealName());
                    }
                }
            }
            
            voList.add(vo);
        }
        
        return new PageResult<>(result.getTotal(), voList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 获取导师创建的实习计划（不分页）
     * @param teacherId 可以是导师的用户ID或teacher_info.id，会自动识别转换
     */
    public List<InternshipPlan> getPlansByTeacherId(Long teacherId) {
        // 转换为teacher_info.id
        Long actualTeacherId = convertToTeacherInfoId(teacherId);
        if (actualTeacherId == null) {
            return new java.util.ArrayList<>();
        }
        
        LambdaQueryWrapper<InternshipPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InternshipPlan::getTeacherId, actualTeacherId);
        wrapper.orderByDesc(InternshipPlan::getCreateTime);
        return internshipPlanMapper.selectList(wrapper);
    }
    
    /**
     * 将传入的ID转换为teacher_info表的ID
     * 优先按user_id查询（前端通常传递user_id）
     */
    private Long convertToTeacherInfoId(Long id) {
        // 优先尝试作为user_id查询
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, id);
        Teacher teacher = teacherMapper.selectOne(wrapper);
        
        if (teacher != null) {
            return teacher.getId();
        }
        
        // 如果查不到，尝试作为teacher_info.id查询
        teacher = teacherMapper.selectById(id);
        if (teacher != null) {
            return teacher.getId();
        }
        
        return null;
    }
    
    /**
     * 删除实习计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long planId) {
        internshipPlanMapper.deleteById(planId);
    }
}

