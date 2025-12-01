package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.Evaluation;
import com.xuesheng.shixi.service.EvaluationService;
import com.xuesheng.shixi.vo.EvaluationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/evaluations")
public class EvaluationController {
    
    @Autowired
    private EvaluationService evaluationService;
    
    /**
     * 创建评价
     */
    @PostMapping
    public Result<Void> createEvaluation(@RequestBody Evaluation evaluation, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            evaluation.setEvaluatorId(userId);
            evaluationService.createEvaluation(evaluation);
            return Result.success("评价提交成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新评价
     */
    @PutMapping("/{id}")
    public Result<Void> updateEvaluation(@PathVariable Long id, 
                                          @RequestBody Evaluation evaluation,
                                          HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            evaluation.setId(id);
            evaluation.setEvaluatorId(userId);
            evaluationService.updateEvaluation(evaluation);
            return Result.success("评价修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除评价（管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteEvaluation(@PathVariable Long id) {
        try {
            evaluationService.deleteEvaluation(id);
            return Result.success("评价已删除");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取对某人的评价
     */
    @GetMapping("/evaluated/{evaluatedId}")
    public Result<List<EvaluationVO>> getEvaluationsByEvaluatedId(
            @PathVariable Long evaluatedId,
            @RequestParam(required = false) Integer evaluationType) {
        try {
            List<EvaluationVO> evaluations = evaluationService.getEvaluationsByEvaluatedId(evaluatedId, evaluationType);
            return Result.success(evaluations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取某人做出的评价
     */
    @GetMapping("/evaluator/{evaluatorId}")
    public Result<List<EvaluationVO>> getEvaluationsByEvaluatorId(
            @PathVariable Long evaluatorId,
            @RequestParam(required = false) Integer evaluationType) {
        try {
            List<EvaluationVO> evaluations = evaluationService.getEvaluationsByEvaluatorId(evaluatorId, evaluationType);
            return Result.success(evaluations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取企业的所有评价
     */
    @GetMapping("/company/{companyId}")
    public Result<List<Evaluation>> getCompanyEvaluations(@PathVariable Long companyId) {
        try {
            List<Evaluation> evaluations = evaluationService.getCompanyEvaluations(companyId);
            return Result.success(evaluations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询评价
     */
    @GetMapping
    public Result<PageResult<EvaluationVO>> listEvaluations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer evaluationType,
            @RequestParam(required = false) Long evaluatedId) {
        try {
            PageResult<EvaluationVO> result = evaluationService.listEvaluations(current, size, evaluationType, evaluatedId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

