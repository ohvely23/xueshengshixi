package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.OperationLog;
import com.xuesheng.shixi.service.OperationLogService;
import com.xuesheng.shixi.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器（管理员功能）
 */
@RestController
@RequestMapping("/operation-logs")
@PreAuthorize("hasRole('ADMIN')")
public class OperationLogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询操作日志
     */
    @GetMapping
    public Result<PageResult<OperationLogVO>> listLogs(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Long operatorId) {
        try {
            PageResult<OperationLogVO> result = operationLogService.listLogs(current, size, operationType, operatorId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

