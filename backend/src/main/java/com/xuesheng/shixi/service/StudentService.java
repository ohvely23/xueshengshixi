package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.Teacher;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.StudentMapper;
import com.xuesheng.shixi.mapper.TeacherMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.vo.StudentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生服务
 */
@Slf4j
@Service
public class StudentService {
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    /**
     * 创建学生信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void createStudent(Student student) {
        studentMapper.insert(student);
    }
    
    /**
     * 更新学生信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStudent(Student student) {
        studentMapper.updateById(student);
    }
    
    /**
     * 根据用户ID获取学生信息
     */
    public Student getStudentByUserId(Long userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        return studentMapper.selectOne(wrapper);
    }
    
    /**
     * 根据导师ID获取学生列表
     */
    /**
     * 根据导师ID获取学生列表
     * @param teacherId 可以是导师的用户ID或teacher_info表的ID，会自动识别
     */
    public List<Student> getStudentsByTeacherId(Long teacherId) {
        log.debug("getStudentsByTeacherId - 输入teacherId: {}", teacherId);
        
        // 转换为teacher_info.id
        Long teacherInfoId = convertToTeacherInfoId(teacherId);
        log.debug("转换后的teacherInfoId: {}", teacherInfoId);
        
        if (teacherInfoId == null) {
            log.warn("无法找到导师信息，teacherId: {}", teacherId);
            return new ArrayList<>();
        }
        
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getTeacherId, teacherInfoId);
        List<Student> students = studentMapper.selectList(wrapper);
        log.debug("查询到的学生数量: {}", students.size());
        return students;
    }
    
    /**
     * 分配导师
     * @param studentId 学生ID
     * @param teacherUserId 导师的用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignTeacher(Long studentId, Long teacherUserId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 检查学生是否已经有导师
        if (student.getTeacherId() != null) {
            throw new RuntimeException("该学生已分配导师，不可重复分配");
        }
        
        // 根据用户ID查找导师ID
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, teacherUserId);
        Teacher teacher = teacherMapper.selectOne(wrapper);
        
        if (teacher == null) {
            throw new RuntimeException("导师不存在");
        }
        
        student.setTeacherId(teacher.getId());
        studentMapper.updateById(student);
    }
    
    /**
     * 分页查询学生
     * @param teacherId 可以是导师的用户ID或teacher_info表的ID，会自动识别
     */
    public PageResult<StudentVO> listStudents(Integer current, Integer size, String keyword, Long teacherId) {
        Page<Student> page = new Page<>(current, size);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            // 先查询匹配的用户
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getRealName, keyword);
            List<User> matchedUsers = userMapper.selectList(userWrapper);
            
            wrapper.and(w -> {
                w.like(Student::getStudentNo, keyword)
                 .or().like(Student::getMajor, keyword)
                 .or().like(Student::getClassName, keyword);
                
                // 如果有匹配的用户姓名，添加到查询条件
                if (!matchedUsers.isEmpty()) {
                    List<Long> userIds = new java.util.ArrayList<>();
                    for (User user : matchedUsers) {
                        userIds.add(user.getId());
                    }
                    w.or().in(Student::getUserId, userIds);
                }
            });
        }
        
        if (teacherId != null) {
            // 尝试将teacherId转换为teacher_info表的ID
            Long actualTeacherId = convertToTeacherInfoId(teacherId);
            if (actualTeacherId != null) {
                wrapper.eq(Student::getTeacherId, actualTeacherId);
            }
        }
        
        Page<Student> result = studentMapper.selectPage(page, wrapper);
        
        // 转换为StudentVO并填充关联信息
        List<StudentVO> studentVOList = new java.util.ArrayList<>();
        for (Student student : result.getRecords()) {
            StudentVO studentVO = new StudentVO();
            BeanUtils.copyProperties(student, studentVO);
            
            // 填充学生姓名、手机、邮箱
            if (student.getUserId() != null) {
                User user = userMapper.selectById(student.getUserId());
                if (user != null) {
                    studentVO.setRealName(user.getRealName());
                    studentVO.setPhone(user.getPhone());
                    studentVO.setEmail(user.getEmail());
                }
            }
            
            // 填充导师姓名
            if (student.getTeacherId() != null) {
                Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                if (teacher != null && teacher.getUserId() != null) {
                    User teacherUser = userMapper.selectById(teacher.getUserId());
                    if (teacherUser != null) {
                        studentVO.setTeacherName(teacherUser.getRealName());
                    }
                }
            }
            
            studentVOList.add(studentVO);
        }
        
        return new PageResult<>(result.getTotal(), studentVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 将传入的ID转换为teacher_info表的ID
     * 优先按user_id查询（前端传递的是user_id）
     * 如果查不到，再尝试作为teacher_info.id
     */
    private Long convertToTeacherInfoId(Long id) {
        // 优先尝试作为user_id查询（前端通常传递user_id）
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
}

