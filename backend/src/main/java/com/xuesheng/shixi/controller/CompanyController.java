package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.Company;
import com.xuesheng.shixi.service.CompanyService;
import com.xuesheng.shixi.vo.CompanyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 企业控制器
 */
@RestController
@RequestMapping("/companies")
public class CompanyController {
    
    @Autowired
    private CompanyService companyService;
    
    /**
     * 创建企业
     */
    @PostMapping
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    public Result<Void> createCompany(@RequestBody Company company) {
        try {
            companyService.createCompany(company);
            return Result.success("企业信息创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新企业信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    public Result<Void> updateCompany(@PathVariable Long id, 
                                       @RequestBody Company company,
                                       HttpServletRequest request) {
        try {
            company.setId(id);
            Long userId = (Long) request.getAttribute("userId");
            String roleCode = (String) request.getAttribute("roleCode");
            
            boolean isAdmin = "ADMIN".equals(roleCode);
            
            // 如果不是管理员，需要验证是否是自己的企业
            if (!isAdmin) {
                company.setUserId(userId);
            }
            
            companyService.updateCompany(company, isAdmin);
            return Result.success("企业信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取当前企业信息
     */
    @GetMapping("/current")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<Company> getCurrentCompany(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Company company = companyService.getCompanyByUserId(userId);
            return Result.success(company);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取企业详情
     */
    @GetMapping("/{id}")
    public Result<Company> getCompanyById(@PathVariable Long id) {
        try {
            Company company = companyService.getCompanyById(id);
            return Result.success(company);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询企业
     */
    @GetMapping
    public Result<PageResult<CompanyVO>> listCompanies(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        try {
            PageResult<CompanyVO> result = companyService.listCompanies(current, size, keyword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

