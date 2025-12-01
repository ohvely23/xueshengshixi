package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.*;
import com.xuesheng.shixi.mapper.*;
import com.xuesheng.shixi.utils.EmailUtils;
import com.xuesheng.shixi.vo.EvaluationVO;
import com.xuesheng.shixi.vo.JobApplicationDetailVO;
import com.xuesheng.shixi.vo.JobApplicationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 求职申请服务
 */
@Slf4j
@Service
public class JobApplicationService {
    
    @Autowired
    private JobApplicationMapper jobApplicationMapper;
    
    @Autowired
    private JobPositionService jobPositionService;
    
    @Autowired
    private CompanyMapper companyMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private JobPositionMapper jobPositionMapper;
    
    @Autowired
    private EmailUtils emailUtils;
    
    @Autowired
    private EvaluationService evaluationService;
    
    @Autowired
    private InternshipPlanMapper internshipPlanMapper;
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 提交求职申请
     */
    @Transactional(rollbackFor = Exception.class)
    public void submitApplication(JobApplication application) {
        // 1. 检查学生是否有实习计划
        LambdaQueryWrapper<InternshipPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(InternshipPlan::getStudentId, application.getStudentId())
                   .in(InternshipPlan::getStatus, 0, 1, 2, 3); // 未开始、进行中、超前、落后
        InternshipPlan plan = internshipPlanMapper.selectOne(planWrapper);
        
        if (plan == null) {
            throw new RuntimeException("您还没有实习计划，请联系导师安排实习计划后再投递简历");
        }
        
        // 2. 检查学生是否已经在实习中（已录用状态）
        LambdaQueryWrapper<JobApplication> ongoingWrapper = new LambdaQueryWrapper<>();
        ongoingWrapper.eq(JobApplication::getStudentId, application.getStudentId())
                      .in(JobApplication::getStatus, 3, 5); // 已录用、实习结束待确认
        if (jobApplicationMapper.selectCount(ongoingWrapper) > 0) {
            throw new RuntimeException("您已经在实习中，一个学生只能同时在一家公司实习");
        }
        
        // 3. 检查是否已申请该岗位
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getStudentId, application.getStudentId())
               .eq(JobApplication::getPositionId, application.getPositionId())
               .in(JobApplication::getStatus, 0, 1, 2, 3); // 待审核、已查看、面试通知、已录用
        
        if (jobApplicationMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("已申请过该岗位");
        }
        
        application.setStatus(0); // 待审核
        jobApplicationMapper.insert(application);
        
        // 发送邮件通知
        try {
            // 获取学生信息
            Student student = studentMapper.selectById(application.getStudentId());
            if (student != null && student.getUserId() != null) {
                User studentUser = userMapper.selectById(student.getUserId());
                
                // 获取岗位信息
                JobPosition position = jobPositionMapper.selectById(application.getPositionId());
                
                // 获取企业信息
                Company company = companyMapper.selectById(application.getCompanyId());
                
                if (studentUser != null && position != null && company != null) {
                    // 获取企业负责人邮箱
                    User companyUser = userMapper.selectById(company.getUserId());
                    if (companyUser != null && companyUser.getEmail() != null) {
                        // 发送邮件给企业
                        emailUtils.sendApplicationNotification(
                            companyUser.getEmail(),
                            studentUser.getRealName(),
                            position.getPositionName()
                        );
                    }
                    
                    // 同时发送邮件给导师（如果学生有导师）
                    if (student.getTeacherId() != null) {
                        Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                        if (teacher != null && teacher.getUserId() != null) {
                            User teacherUser = userMapper.selectById(teacher.getUserId());
                            if (teacherUser != null && teacherUser.getEmail() != null) {
                                // 发送邮件给导师
                                emailUtils.sendApplicationNotificationToTeacher(
                                    teacherUser.getEmail(),
                                    studentUser.getRealName(),
                                    position.getPositionName(),
                                    company.getCompanyName()
                                );
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 邮件发送失败不影响主流程
            System.err.println("发送申请通知邮件失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新申请状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateApplicationStatus(Long applicationId, Integer status, String feedback) {
        JobApplication application = jobApplicationMapper.selectById(applicationId);
        if (application != null) {
            Integer oldStatus = application.getStatus();
            application.setStatus(status);
            if (feedback != null) {
                application.setCompanyFeedback(feedback);
            }
            
            // 如果是录用，增加岗位已招人数
            if (status == 3) {
                jobPositionService.increaseHiredNumber(application.getPositionId());
                
                // 更新学生的实习计划状态为"进行中"
                updateInternshipPlanStatus(application.getStudentId(), 1);
            }
            
            // 如果是实习已完成，更新实习计划状态为"已完成"
            if (status == 6) {
                updateInternshipPlanStatus(application.getStudentId(), 4);
            }
            
            jobApplicationMapper.updateById(application);
            
            // 发送邮件通知学生
            if (oldStatus != status) {
                try {
                    // 获取学生信息
                    Student student = studentMapper.selectById(application.getStudentId());
                    if (student != null && student.getUserId() != null) {
                        User studentUser = userMapper.selectById(student.getUserId());
                        
                        // 获取岗位信息
                        JobPosition position = jobPositionMapper.selectById(application.getPositionId());
                        
                        // 获取企业信息
                        Company company = companyMapper.selectById(application.getCompanyId());
                        
                        if (studentUser != null && studentUser.getEmail() != null && 
                            position != null && company != null) {
                            
                            String statusText = "";
                            
                            // 根据不同状态发送不同邮件给学生
                            switch (status) {
                                case 2: // 面试通知
                                    emailUtils.sendInterviewNotification(
                                        studentUser.getEmail(),
                                        company.getCompanyName(),
                                        position.getPositionName(),
                                        feedback
                                    );
                                    statusText = "面试通知";
                                    break;
                                case 3: // 已录用
                                    emailUtils.sendOfferNotification(
                                        studentUser.getEmail(),
                                        company.getCompanyName(),
                                        position.getPositionName(),
                                        feedback
                                    );
                                    statusText = "已录用";
                                    break;
                                case 4: // 已拒绝
                                    emailUtils.sendRejectionNotification(
                                        studentUser.getEmail(),
                                        company.getCompanyName(),
                                        position.getPositionName(),
                                        feedback
                                    );
                                    statusText = "已拒绝";
                                    break;
                            }
                            
                            // 同时发送邮件给导师（如果学生有导师）
                            if (!statusText.isEmpty() && student.getTeacherId() != null) {
                                Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                                if (teacher != null && teacher.getUserId() != null) {
                                    User teacherUser = userMapper.selectById(teacher.getUserId());
                                    if (teacherUser != null && teacherUser.getEmail() != null) {
                                        emailUtils.sendApplicationStatusUpdateToTeacher(
                                            teacherUser.getEmail(),
                                            studentUser.getRealName(),
                                            company.getCompanyName(),
                                            position.getPositionName(),
                                            statusText,
                                            feedback
                                        );
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // 邮件发送失败不影响主流程
                    System.err.println("发送状态变更通知邮件失败：" + e.getMessage());
                }
            }
        }
    }
    
    /**
     * 分页查询申请（学生查看自己的申请）
     */
    public PageResult<JobApplicationVO> listApplicationsByStudent(Integer current, Integer size, Long studentId) {
        Page<JobApplication> page = new Page<>(current, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getStudentId, studentId);
        wrapper.orderByDesc(JobApplication::getCreateTime);
        
        Page<JobApplication> result = jobApplicationMapper.selectPage(page, wrapper);
        
        // 转换为JobApplicationVO并填充关联信息
        List<JobApplicationVO> applicationVOList = new ArrayList<>();
        for (JobApplication application : result.getRecords()) {
            JobApplicationVO applicationVO = new JobApplicationVO();
            BeanUtils.copyProperties(application, applicationVO);
            
            // 填充岗位名称
            if (application.getPositionId() != null) {
                JobPosition position = jobPositionMapper.selectById(application.getPositionId());
                if (position != null) {
                    applicationVO.setPositionName(position.getPositionName());
                }
            }
            
            // 填充公司名称
            if (application.getCompanyId() != null) {
                Company company = companyMapper.selectById(application.getCompanyId());
                if (company != null) {
                    applicationVO.setCompanyName(company.getCompanyName());
                }
            }
            
            applicationVOList.add(applicationVO);
        }
        
        return new PageResult<>(result.getTotal(), applicationVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 分页查询申请（企业查看收到的申请）
     */
    public PageResult<JobApplicationVO> listApplicationsByCompany(Integer current, Integer size, 
                                                                 Long companyId, Integer status) {
        Page<JobApplication> page = new Page<>(current, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getCompanyId, companyId);
        
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        
        wrapper.orderByDesc(JobApplication::getCreateTime);
        
        Page<JobApplication> result = jobApplicationMapper.selectPage(page, wrapper);
        
        // 转换为JobApplicationVO并填充关联信息
        List<JobApplicationVO> applicationVOList = new ArrayList<>();
        for (JobApplication application : result.getRecords()) {
            JobApplicationVO applicationVO = new JobApplicationVO();
            BeanUtils.copyProperties(application, applicationVO);
            
            // 填充学生姓名
            if (application.getStudentId() != null) {
                Student student = studentMapper.selectById(application.getStudentId());
                if (student != null && student.getUserId() != null) {
                    User user = userMapper.selectById(student.getUserId());
                    if (user != null) {
                        applicationVO.setStudentName(user.getRealName());
                    }
                }
            }
            
            // 填充岗位名称
            if (application.getPositionId() != null) {
                JobPosition position = jobPositionMapper.selectById(application.getPositionId());
                if (position != null) {
                    applicationVO.setPositionName(position.getPositionName());
                }
            }
            
            applicationVOList.add(applicationVO);
        }
        
        return new PageResult<>(result.getTotal(), applicationVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 获取导师的学生申请列表
     * @param teacherId 导师ID（可以是user_id或teacher_info.id）
     */
    public PageResult<JobApplicationVO> listApplicationsByTeacher(Long teacherId, Integer status, 
                                                                  Integer current, Integer size) {
        log.debug("查询导师申请列表 - teacherId: {}, status: {}", teacherId, status);
        
        // 先获取导师的所有学生
        List<Student> students = studentService.getStudentsByTeacherId(teacherId);
        log.debug("导师的学生数量: {}", students.size());
        
        if (students.isEmpty()) {
            log.warn("导师 {} 没有学生", teacherId);
            return new PageResult<>(0L, new ArrayList<>(), (long)current, (long)size);
        }
        
        // 提取学生ID列表
        List<Long> studentIds = new ArrayList<>();
        for (Student student : students) {
            studentIds.add(student.getId());
        }
        log.debug("学生ID列表: {}", studentIds);
        
        // 查询这些学生的申请
        Page<JobApplication> page = new Page<>(current, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(JobApplication::getStudentId, studentIds);
        
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        
        wrapper.orderByDesc(JobApplication::getCreateTime);
        
        Page<JobApplication> result = jobApplicationMapper.selectPage(page, wrapper);
        log.debug("查询到的申请数量: {}", result.getRecords().size());
        
        // 转换为JobApplicationVO并填充关联信息
        List<JobApplicationVO> applicationVOList = new ArrayList<>();
        for (JobApplication application : result.getRecords()) {
            JobApplicationVO applicationVO = new JobApplicationVO();
            BeanUtils.copyProperties(application, applicationVO);
            
            // 填充学生姓名
            if (application.getStudentId() != null) {
                Student student = studentMapper.selectById(application.getStudentId());
                if (student != null && student.getUserId() != null) {
                    User user = userMapper.selectById(student.getUserId());
                    if (user != null) {
                        applicationVO.setStudentName(user.getRealName());
                    }
                }
            }
            
            // 填充岗位名称
            if (application.getPositionId() != null) {
                JobPosition position = jobPositionMapper.selectById(application.getPositionId());
                if (position != null) {
                    applicationVO.setPositionName(position.getPositionName());
                }
            }
            
            // 填充企业名称
            if (application.getCompanyId() != null) {
                Company company = companyMapper.selectById(application.getCompanyId());
                if (company != null) {
                    applicationVO.setCompanyName(company.getCompanyName());
                }
            }
            
            applicationVOList.add(applicationVO);
        }
        
        log.debug("返回的申请VO数量: {}", applicationVOList.size());
        return new PageResult<>(result.getTotal(), applicationVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 获取申请详情
     */
    public JobApplication getApplicationById(Long applicationId) {
        return jobApplicationMapper.selectById(applicationId);
    }
    
    /**
     * 获取学生已被录用的企业列表
     */
    public List<Company> getHiredCompanies(Long studentId) {
        // 查询学生所有已录用的申请
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getStudentId, studentId);
        wrapper.eq(JobApplication::getStatus, 3); // 已录用
        
        List<JobApplication> applications = jobApplicationMapper.selectList(wrapper);
        
        // 提取企业ID（去重）
        Set<Long> companyIds = new HashSet<>();
        for (JobApplication application : applications) {
            if (application.getCompanyId() != null) {
                companyIds.add(application.getCompanyId());
            }
        }
        
        // 查询企业信息
        List<Company> companies = new ArrayList<>();
        for (Long companyId : companyIds) {
            Company company = companyMapper.selectById(companyId);
            if (company != null) {
                companies.add(company);
            }
        }
        
        return companies;
    }
    
    /**
     * 获取申请详情（包含学生、导师、评价等完整信息）
     */
    public JobApplicationDetailVO getApplicationDetail(Long applicationId) {
        // 查询申请基本信息
        JobApplication application = jobApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new RuntimeException("申请不存在");
        }
        
        JobApplicationDetailVO detailVO = new JobApplicationDetailVO();
        BeanUtils.copyProperties(application, detailVO);
        
        // 填充岗位名称
        if (application.getPositionId() != null) {
            JobPosition position = jobPositionMapper.selectById(application.getPositionId());
            if (position != null) {
                detailVO.setPositionName(position.getPositionName());
            }
        }
        
        // 填充公司名称
        if (application.getCompanyId() != null) {
            Company company = companyMapper.selectById(application.getCompanyId());
            if (company != null) {
                detailVO.setCompanyName(company.getCompanyName());
            }
        }
        
        // 填充学生姓名和导师信息
        if (application.getStudentId() != null) {
            Student student = studentMapper.selectById(application.getStudentId());
            if (student != null && student.getUserId() != null) {
                User studentUser = userMapper.selectById(student.getUserId());
                if (studentUser != null) {
                    detailVO.setStudentName(studentUser.getRealName());
                }
                
                // 填充导师信息
                if (student.getTeacherId() != null) {
                    Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                    if (teacher != null && teacher.getUserId() != null) {
                        User teacherUser = userMapper.selectById(teacher.getUserId());
                        if (teacherUser != null) {
                            JobApplicationDetailVO.TeacherInfo teacherInfo = new JobApplicationDetailVO.TeacherInfo();
                            teacherInfo.setTeacherId(teacher.getId());
                            teacherInfo.setTeacherName(teacherUser.getRealName());
                            teacherInfo.setPhone(teacherUser.getPhone());
                            teacherInfo.setEmail(teacherUser.getEmail());
                            detailVO.setTeacherInfo(teacherInfo);
                            
                            // 填充导师对学生的评价（评价类型：1-导师评价学生）
                            List<EvaluationVO> teacherEvaluations = evaluationService.getEvaluationsByEvaluatedId(student.getUserId(), 1);
                            detailVO.setTeacherEvaluations(teacherEvaluations);
                            
                            // 填充学生对导师的评价（评价类型：2-学生评价导师）
                            List<EvaluationVO> studentEvaluations = evaluationService.getEvaluationsByEvaluatorId(student.getUserId(), 2);
                            detailVO.setStudentEvaluations(studentEvaluations);
                        }
                    }
                }
                
                // 填充企业对学生的评价（评价类型：3-企业评价学生）
                // evaluatedId应该是student_info.id，不是user_id
                List<EvaluationVO> companyEvaluations = evaluationService.getEvaluationsByEvaluatedId(student.getId(), 3);
                detailVO.setCompanyEvaluations(companyEvaluations);
            }
        }
        
        return detailVO;
    }
    
    /**
     * 更新学生的实习计划状态
     * @param studentId 学生ID
     * @param status 新状态（1-进行中，4-已完成）
     */
    private void updateInternshipPlanStatus(Long studentId, Integer status) {
        try {
            LambdaQueryWrapper<InternshipPlan> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InternshipPlan::getStudentId, studentId)
                   .in(InternshipPlan::getStatus, 0, 1, 2, 3); // 未开始、进行中、超前、落后
            
            InternshipPlan plan = internshipPlanMapper.selectOne(wrapper);
            if (plan != null) {
                plan.setStatus(status);
                if (status == 1) {
                    // 进行中，进度设为10%
                    plan.setProgress(10);
                } else if (status == 4) {
                    // 已完成，进度设为100%
                    plan.setProgress(100);
                }
                internshipPlanMapper.updateById(plan);
            }
        } catch (Exception e) {
            // 更新实习计划失败不影响主流程
            System.err.println("更新实习计划状态失败：" + e.getMessage());
        }
    }
}

