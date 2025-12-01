package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.OperationLog;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.OperationLogMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.vo.OperationLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作日志服务
 */
@Service
public class OperationLogService {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 记录操作日志
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordLog(OperationLog log) {
        operationLogMapper.insert(log);
    }
    
    /**
     * 分页查询操作日志
     */
    public PageResult<OperationLogVO> listLogs(Integer current, Integer size, 
                                                String operationType, Long operatorId) {
        Page<OperationLog> page = new Page<>(current, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        
        if (operatorId != null) {
            wrapper.eq(OperationLog::getOperatorId, operatorId);
        }
        
        wrapper.orderByDesc(OperationLog::getCreateTime);
        
        Page<OperationLog> result = operationLogMapper.selectPage(page, wrapper);
        
        // 转换为OperationLogVO并填充操作人姓名
        java.util.List<OperationLogVO> logVOList = new java.util.ArrayList<>();
        for (OperationLog log : result.getRecords()) {
            OperationLogVO logVO = new OperationLogVO();
            BeanUtils.copyProperties(log, logVO);
            
            // 如果数据库中已有operatorName，直接使用；否则查询
            if (log.getOperatorName() == null || log.getOperatorName().isEmpty()) {
                if (log.getOperatorId() != null) {
                    User operator = userMapper.selectById(log.getOperatorId());
                    if (operator != null) {
                        logVO.setOperatorName(operator.getRealName());
                    }
                }
            }
            
            logVOList.add(logVO);
        }
        
        return new PageResult<>(result.getTotal(), logVOList, result.getCurrent(), result.getSize());
    }
}

