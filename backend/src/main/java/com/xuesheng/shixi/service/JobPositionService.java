package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.Company;
import com.xuesheng.shixi.entity.JobPosition;
import com.xuesheng.shixi.mapper.CompanyMapper;
import com.xuesheng.shixi.mapper.JobPositionMapper;
import com.xuesheng.shixi.vo.JobPositionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 岗位服务
 */
@Service
public class JobPositionService {
    
    @Autowired
    private JobPositionMapper jobPositionMapper;
    
    @Autowired
    private CompanyMapper companyMapper;
    
    /**
     * 发布岗位
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPosition(JobPosition position) {
        position.setStatus(0); // 招聘中
        position.setHiredNumber(0);
        position.setPublishTime(LocalDateTime.now());
        jobPositionMapper.insert(position);
    }
    
    /**
     * 更新岗位
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePosition(JobPosition position) {
        jobPositionMapper.updateById(position);
    }
    
    /**
     * 更新岗位状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePositionStatus(Long positionId, Integer status) {
        JobPosition position = jobPositionMapper.selectById(positionId);
        if (position != null) {
            position.setStatus(status);
            jobPositionMapper.updateById(position);
        }
    }
    
    /**
     * 删除岗位（下架）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePosition(Long positionId) {
        // 下架岗位，不是真正删除，而是将状态改为已下架
        JobPosition position = jobPositionMapper.selectById(positionId);
        if (position != null) {
            position.setStatus(2); // 2-已下架
            jobPositionMapper.updateById(position);
        }
    }
    
    /**
     * 增加已招人数
     */
    @Transactional(rollbackFor = Exception.class)
    public void increaseHiredNumber(Long positionId) {
        JobPosition position = jobPositionMapper.selectById(positionId);
        if (position != null) {
            position.setHiredNumber(position.getHiredNumber() + 1);
            
            // 如果招满了，更新状态
            if (position.getHiredNumber() >= position.getRecruitNumber()) {
                position.setStatus(2); // 已下架
            }
            
            jobPositionMapper.updateById(position);
        }
    }
    
    /**
     * 分页查询岗位
     */
    public PageResult<JobPositionVO> listPositions(Integer current, Integer size, 
                                                    Long companyId, String keyword, Integer status) {
        System.out.println("=== 查询岗位参数 ===");
        System.out.println("companyId: " + companyId);
        System.out.println("keyword: " + keyword);
        System.out.println("status: " + status);
        
        Page<JobPosition> page = new Page<>(current, size);
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        
        if (companyId != null) {
            wrapper.eq(JobPosition::getCompanyId, companyId);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(JobPosition::getPositionName, keyword)
                   .or().like(JobPosition::getWorkLocation, keyword)
                   .or().like(JobPosition::getPositionType, keyword));
        }
        
        if (status != null) {
            System.out.println("status 不为 null，值为: " + status);
            if (status >= 0) {
                // 指定状态查询（0, 1, 2）
                System.out.println("查询指定状态: " + status);
                wrapper.eq(JobPosition::getStatus, status);
            } else {
                System.out.println("status < 0，不添加状态过滤，显示所有状态");
            }
        } else {
            // status 为 null 时，默认只显示招聘中和暂停的岗位（不显示已下架）
            System.out.println("status 为 null，只显示状态 0 和 1");
            wrapper.in(JobPosition::getStatus, 0, 1);
        }
        
        wrapper.orderByDesc(JobPosition::getPublishTime);
        
        Page<JobPosition> result = jobPositionMapper.selectPage(page, wrapper);
        System.out.println("查询结果数量: " + result.getRecords().size());
        
        // 转换为JobPositionVO并填充企业名称
        java.util.List<JobPositionVO> positionVOList = new java.util.ArrayList<>();
        for (JobPosition position : result.getRecords()) {
            JobPositionVO positionVO = new JobPositionVO();
            BeanUtils.copyProperties(position, positionVO);
            
            // 填充企业名称
            if (position.getCompanyId() != null) {
                Company company = companyMapper.selectById(position.getCompanyId());
                if (company != null) {
                    positionVO.setCompanyName(company.getCompanyName());
                }
            }
            
            positionVOList.add(positionVO);
        }
        
        return new PageResult<>(result.getTotal(), positionVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 获取岗位详情
     */
    public JobPosition getPositionById(Long positionId) {
        return jobPositionMapper.selectById(positionId);
    }
}

