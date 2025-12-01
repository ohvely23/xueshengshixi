package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.Company;
import com.xuesheng.shixi.entity.Evaluation;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.Teacher;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.CompanyMapper;
import com.xuesheng.shixi.mapper.EvaluationMapper;
import com.xuesheng.shixi.mapper.StudentMapper;
import com.xuesheng.shixi.mapper.TeacherMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.vo.EvaluationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评价服务
 * 评价类型：1-导师评价学生 2-学生评价导师 3-企业评价学生 4-学生评价企业
 */
@Slf4j
@Service
public class EvaluationService {
    
    @Autowired
    private EvaluationMapper evaluationMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private CompanyMapper companyMapper;
    
    /**
     * 创建评价
     */
    @Transactional(rollbackFor = Exception.class)
    public void createEvaluation(Evaluation evaluation) {
        evaluationMapper.insert(evaluation);
    }
    
    /**
     * 更新评价
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateEvaluation(Evaluation evaluation) {
        // 验证权限：只能修改自己的评价
        Evaluation existing = evaluationMapper.selectById(evaluation.getId());
        if (existing == null) {
            throw new RuntimeException("评价不存在");
        }
        if (!existing.getEvaluatorId().equals(evaluation.getEvaluatorId())) {
            throw new RuntimeException("无权限修改该评价");
        }
        
        // 只更新评分和内容
        existing.setRating(evaluation.getRating());
        existing.setContent(evaluation.getContent());
        evaluationMapper.updateById(existing);
    }
    
    /**
     * 删除评价（管理员功能）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteEvaluation(Long evaluationId) {
        evaluationMapper.deleteById(evaluationId);
    }
    
    /**
     * 获取对某人的评价列表
     */
    public List<EvaluationVO> getEvaluationsByEvaluatedId(Long evaluatedId, Integer evaluationType) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getEvaluatedId, evaluatedId);
        
        if (evaluationType != null) {
            wrapper.eq(Evaluation::getEvaluationType, evaluationType);
        }
        
        wrapper.orderByDesc(Evaluation::getCreateTime);
        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);
        
        // 转换为EvaluationVO并填充用户姓名
        List<EvaluationVO> evaluationVOList = new java.util.ArrayList<>();
        for (Evaluation evaluation : evaluations) {
            EvaluationVO evaluationVO = new EvaluationVO();
            BeanUtils.copyProperties(evaluation, evaluationVO);
            
            // 填充评价人姓名
            if (evaluation.getEvaluatorId() != null) {
                User evaluator = userMapper.selectById(evaluation.getEvaluatorId());
                if (evaluator != null) {
                    evaluationVO.setEvaluatorName(evaluator.getRealName());
                }
            }
            
            // 填充被评价人姓名
            if (evaluation.getEvaluatedId() != null) {
                User evaluated = userMapper.selectById(evaluation.getEvaluatedId());
                if (evaluated != null) {
                    evaluationVO.setEvaluatedName(evaluated.getRealName());
                }
            }
            
            evaluationVOList.add(evaluationVO);
        }
        
        return evaluationVOList;
    }
    
    /**
     * 获取某人做出的评价列表
     */
    public List<EvaluationVO> getEvaluationsByEvaluatorId(Long evaluatorId, Integer evaluationType) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getEvaluatorId, evaluatorId);
        
        if (evaluationType != null) {
            wrapper.eq(Evaluation::getEvaluationType, evaluationType);
        }
        
        wrapper.orderByDesc(Evaluation::getCreateTime);
        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);
        
        // 转换为EvaluationVO并填充用户姓名
        List<EvaluationVO> evaluationVOList = new java.util.ArrayList<>();
        for (Evaluation evaluation : evaluations) {
            EvaluationVO evaluationVO = new EvaluationVO();
            BeanUtils.copyProperties(evaluation, evaluationVO);
            
            // 填充评价人姓名
            if (evaluation.getEvaluatorId() != null) {
                User evaluator = userMapper.selectById(evaluation.getEvaluatorId());
                if (evaluator != null) {
                    evaluationVO.setEvaluatorName(evaluator.getRealName());
                }
            }
            
            // 填充被评价人姓名
            if (evaluation.getEvaluatedId() != null) {
                User evaluated = userMapper.selectById(evaluation.getEvaluatedId());
                if (evaluated != null) {
                    evaluationVO.setEvaluatedName(evaluated.getRealName());
                }
            }
            
            evaluationVOList.add(evaluationVO);
        }
        
        return evaluationVOList;
    }
    
    /**
     * 获取企业的所有评价
     */
    public List<Evaluation> getCompanyEvaluations(Long companyId) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getRelatedId, companyId);
        wrapper.eq(Evaluation::getEvaluationType, 4); // 学生评价企业
        wrapper.orderByDesc(Evaluation::getCreateTime);
        return evaluationMapper.selectList(wrapper);
    }
    
    /**
     * 分页查询评价
     */
    public PageResult<EvaluationVO> listEvaluations(Integer current, Integer size, 
                                                     Integer evaluationType, Long evaluatedId) {
        Page<Evaluation> page = new Page<>(current, size);
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        
        if (evaluationType != null) {
            wrapper.eq(Evaluation::getEvaluationType, evaluationType);
        }
        
        if (evaluatedId != null) {
            wrapper.eq(Evaluation::getEvaluatedId, evaluatedId);
        }
        
        wrapper.orderByDesc(Evaluation::getCreateTime);
        
        Page<Evaluation> result = evaluationMapper.selectPage(page, wrapper);
        
        // 转换为EvaluationVO并填充用户姓名
        java.util.List<EvaluationVO> evaluationVOList = new java.util.ArrayList<>();
        for (Evaluation evaluation : result.getRecords()) {
            EvaluationVO evaluationVO = new EvaluationVO();
            BeanUtils.copyProperties(evaluation, evaluationVO);
            
            // 填充评价人姓名
            if (evaluation.getEvaluatorId() != null) {
                User evaluator = userMapper.selectById(evaluation.getEvaluatorId());
                if (evaluator != null) {
                    evaluationVO.setEvaluatorName(evaluator.getRealName());
                }
            }
            
            // 填充被评价人姓名（根据评价类型判断）
            if (evaluation.getEvaluatedId() != null && evaluation.getEvaluationType() != null) {
                String evaluatedName = getEvaluatedName(evaluation.getEvaluatedId(), evaluation.getEvaluationType());
                evaluationVO.setEvaluatedName(evaluatedName);
            }
            
            evaluationVOList.add(evaluationVO);
        }
        
        return new PageResult<>(result.getTotal(), evaluationVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 根据评价类型获取被评价人姓名
     * @param evaluatedId 被评价人ID
     * @param evaluationType 评价类型：1-导师评价学生 2-学生评价导师 3-企业评价学生 4-学生评价企业
     * @return 被评价人姓名
     */
    private String getEvaluatedName(Long evaluatedId, Integer evaluationType) {
        try {
            switch (evaluationType) {
                case 1: // 导师评价学生
                case 3: // 企业评价学生
                    // evaluatedId 是 student_info.id
                    Student student = studentMapper.selectById(evaluatedId);
                    if (student != null && student.getUserId() != null) {
                        User user = userMapper.selectById(student.getUserId());
                        if (user != null) {
                            return user.getRealName();
                        }
                    }
                    break;
                    
                case 2: // 学生评价导师
                    // evaluatedId 是 teacher_info.id
                    Teacher teacher = teacherMapper.selectById(evaluatedId);
                    if (teacher != null && teacher.getUserId() != null) {
                        User user = userMapper.selectById(teacher.getUserId());
                        if (user != null) {
                            return user.getRealName();
                        }
                    }
                    break;
                    
                case 4: // 学生评价企业
                    // evaluatedId 是 company_info.id
                    Company company = companyMapper.selectById(evaluatedId);
                    if (company != null) {
                        return company.getCompanyName();
                    }
                    break;
            }
        } catch (Exception e) {
            log.error("获取被评价人姓名失败: evaluatedId={}, evaluationType={}", evaluatedId, evaluationType, e);
        }
        return "未知";
    }
}

