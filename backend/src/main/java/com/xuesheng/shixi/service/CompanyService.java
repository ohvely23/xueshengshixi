package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.Company;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.CompanyMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.vo.CompanyVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 企业服务
 */
@Service
public class CompanyService {
    
    @Autowired
    private CompanyMapper companyMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 创建企业
     */
    @Transactional(rollbackFor = Exception.class)
    public void createCompany(Company company) {
        companyMapper.insert(company);
    }
    
    /**
     * 更新企业信息
     */
    @Transactional(rollbackFor = Exception.class)
    /**
     * 更新企业信息
     * @param company 企业信息
     * @param isAdmin 是否是管理员操作
     */
    public void updateCompany(Company company, boolean isAdmin) {
        Company existing = companyMapper.selectById(company.getId());
        if (existing == null) {
            throw new RuntimeException("企业不存在");
        }
        
        // 如果不是管理员，验证权限：只能更新自己的企业
        if (!isAdmin && !existing.getUserId().equals(company.getUserId())) {
            throw new RuntimeException("无权限修改该企业信息");
        }
        
        // 管理员可以修改任何企业，但不应该修改userId
        if (isAdmin) {
            company.setUserId(existing.getUserId());
        }
        
        companyMapper.updateById(company);
    }
    
    /**
     * 根据用户ID获取企业
     */
    public Company getCompanyByUserId(Long userId) {
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Company::getUserId, userId);
        return companyMapper.selectOne(wrapper);
    }
    
    /**
     * 获取企业详情
     */
    public Company getCompanyById(Long companyId) {
        return companyMapper.selectById(companyId);
    }
    
    /**
     * 分页查询企业
     */
    public PageResult<CompanyVO> listCompanies(Integer current, Integer size, String keyword) {
        Page<Company> page = new Page<>(current, size);
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Company::getCompanyName, keyword)
                   .or().like(Company::getIndustry, keyword)
                   .or().like(Company::getAddress, keyword);
        }
        
        Page<Company> result = companyMapper.selectPage(page, wrapper);
        
        // 转换为CompanyVO并填充用户邮箱信息
        java.util.List<CompanyVO> companyVOList = new java.util.ArrayList<>();
        for (Company company : result.getRecords()) {
            CompanyVO companyVO = new CompanyVO();
            BeanUtils.copyProperties(company, companyVO);
            
            // 填充用户邮箱
            if (company.getUserId() != null) {
                User user = userMapper.selectById(company.getUserId());
                if (user != null) {
                    companyVO.setEmail(user.getEmail());
                }
            }
            
            companyVOList.add(companyVO);
        }
        
        return new PageResult<>(result.getTotal(), companyVOList, result.getCurrent(), result.getSize());
    }
}

