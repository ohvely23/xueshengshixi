package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.service.StudentService;
import com.xuesheng.shixi.vo.StudentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 学生控制器
 */
@RestController
@RequestMapping("/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 创建学生信息
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> createStudent(@RequestBody Student student) {
        try {
            studentService.createStudent(student);
            return Result.success("学生信息创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新学生信息
     */
    @PutMapping("/{id}")
    public Result<Void> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        try {
            student.setId(id);
            studentService.updateStudent(student);
            return Result.success("学生信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取当前学生信息
     */
    @GetMapping("/current")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Student> getCurrentStudent(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Student student = studentService.getStudentByUserId(userId);
            return Result.success(student);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据导师ID获取学生列表
     */
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<List<Student>> getStudentsByTeacher(@PathVariable Long teacherId) {
        try {
            List<Student> students = studentService.getStudentsByTeacherId(teacherId);
            return Result.success(students);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分配导师（管理员）
     * @param studentId 学生ID
     * @param teacherId 导师的用户ID（不是teacher_info表的ID）
     */
    @PutMapping("/{studentId}/assign-teacher")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "学生管理", operationType = "分配导师", description = "为学生分配导师")
    public Result<Void> assignTeacher(@PathVariable Long studentId, @RequestParam Long teacherId) {
        try {
            // teacherId实际是导师的用户ID，service层会转换为teacher_info表的ID
            studentService.assignTeacher(studentId, teacherId);
            return Result.success("导师分配成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询学生
     */
    @GetMapping
    public Result<PageResult<StudentVO>> listStudents(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long teacherId) {
        try {
            PageResult<StudentVO> result = studentService.listStudents(current, size, keyword, teacherId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

