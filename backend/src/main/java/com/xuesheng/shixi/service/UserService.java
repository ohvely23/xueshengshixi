package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.*;
import com.xuesheng.shixi.mapper.*;
import com.xuesheng.shixi.utils.PasswordUtils;
import com.xuesheng.shixi.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务
 */
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private CompanyMapper companyMapper;
    
    /**
     * 创建用户
     */
    @Transactional(rollbackFor = Exception.class)
    public User createUser(User user, String roleCode) {
        // 检查用户名是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 设置默认密码
        user.setPassword(PasswordUtils.encode(PasswordUtils.generateDefaultPassword()));
        user.setFirstLogin(1);
        user.setStatus(0);
        
        userMapper.insert(user);
        
        // 分配角色
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleCode, roleCode);
        Role role = roleMapper.selectOne(roleWrapper);
        
        if (role != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
            
            // 根据角色自动创建对应的info表记录
            createUserInfoByRole(user.getId(), roleCode);
        }
        
        return user;
    }
    
    /**
     * 根据角色创建对应的info表记录
     */
    private void createUserInfoByRole(Long userId, String roleCode) {
        try {
            switch (roleCode) {
                case "STUDENT":
                    // 创建学生信息
                    Student student = new Student();
                    student.setUserId(userId);
                    student.setStudentNo(generateStudentNo()); // 自动生成学号
                    student.setMajor("");
                    student.setClassName("");
                    student.setGrade("");
                    student.setInternshipStatus(0); // 未开始实习
                    studentMapper.insert(student);
                    break;
                    
                case "TEACHER":
                    // 创建导师信息
                    Teacher teacher = new Teacher();
                    teacher.setUserId(userId);
                    teacher.setTeacherNo(generateTeacherNo()); // 自动生成工号
                    teacher.setTitle("");
                    teacher.setDepartment("");
                    teacher.setExpertise("");
                    teacherMapper.insert(teacher);
                    break;
                    
                case "COMPANY":
                    // 创建企业信息
                    Company company = new Company();
                    company.setUserId(userId);
                    company.setCompanyName("");
                    company.setCreditCode("");
                    company.setCompanyType("");
                    company.setIndustry("");
                    company.setScale("");
                    company.setAddress("");
                    companyMapper.insert(company);
                    break;
                    
                default:
                    // ADMIN角色不需要创建info表
                    break;
            }
        } catch (Exception e) {
            throw new RuntimeException("创建用户信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 生成学号：格式为 年份 + 4位递增序号（例如：20250001）
     */
    private String generateStudentNo() {
        // 获取当前年份
        String year = String.valueOf(java.time.Year.now().getValue());
        
        // 查询当前年份最大的学号（排除空字符串）
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Student::getStudentNo, year)
               .isNotNull(Student::getStudentNo)
               .ne(Student::getStudentNo, "")
               .orderByDesc(Student::getStudentNo)
               .last("LIMIT 1");
        
        Student lastStudent = studentMapper.selectOne(wrapper);
        
        int nextNumber = 1;
        if (lastStudent != null && lastStudent.getStudentNo() != null && !lastStudent.getStudentNo().isEmpty()) {
            try {
                // 提取序号部分并加1
                String lastNo = lastStudent.getStudentNo();
                if (lastNo.length() == 8) { // 年份(4位) + 序号(4位)
                    String numberPart = lastNo.substring(4);
                    nextNumber = Integer.parseInt(numberPart) + 1;
                }
            } catch (Exception e) {
                // 解析失败，从1开始
                nextNumber = 1;
            }
        }
        
        // 格式化为4位数字，不足补0
        return year + String.format("%04d", nextNumber);
    }
    
    /**
     * 生成工号：格式为 T + 年份后两位 + 4位递增序号（例如：T250001）
     */
    private String generateTeacherNo() {
        // 获取当前年份后两位
        String yearSuffix = String.valueOf(java.time.Year.now().getValue()).substring(2);
        String prefix = "T" + yearSuffix;
        
        // 查询当前年份最大的工号（排除空字符串）
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Teacher::getTeacherNo, prefix)
               .isNotNull(Teacher::getTeacherNo)
               .ne(Teacher::getTeacherNo, "")
               .orderByDesc(Teacher::getTeacherNo)
               .last("LIMIT 1");
        
        Teacher lastTeacher = teacherMapper.selectOne(wrapper);
        
        int nextNumber = 1;
        if (lastTeacher != null && lastTeacher.getTeacherNo() != null && !lastTeacher.getTeacherNo().isEmpty()) {
            try {
                // 提取序号部分并加1
                String lastNo = lastTeacher.getTeacherNo();
                if (lastNo.length() == 7) { // T(1位) + 年份(2位) + 序号(4位)
                    String numberPart = lastNo.substring(3);
                    nextNumber = Integer.parseInt(numberPart) + 1;
                }
            } catch (Exception e) {
                // 解析失败，从1开始
                nextNumber = 1;
            }
        }
        
        // 格式化为4位数字，不足补0
        return prefix + String.format("%04d", nextNumber);
    }
    
    /**
     * 更新用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(User user) {
        userMapper.updateById(user);
    }
    
    /**
     * 删除用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        // 先查询用户角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, userId);
        UserRole userRole = userRoleMapper.selectOne(urWrapper);
        
        if (userRole != null) {
            Role role = roleMapper.selectById(userRole.getRoleId());
            if (role != null) {
                // 根据角色删除对应的info表记录
                deleteUserInfoByRole(userId, role.getRoleCode());
            }
            
            // 删除用户角色关联
            userRoleMapper.delete(urWrapper);
        }
        
        // 删除用户
        userMapper.deleteById(userId);
    }
    
    /**
     * 根据角色删除对应的info表记录
     */
    private void deleteUserInfoByRole(Long userId, String roleCode) {
        try {
            switch (roleCode) {
                case "STUDENT":
                    // 删除学生信息
                    LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
                    studentWrapper.eq(Student::getUserId, userId);
                    studentMapper.delete(studentWrapper);
                    break;
                    
                case "TEACHER":
                    // 删除导师信息
                    LambdaQueryWrapper<Teacher> teacherWrapper = new LambdaQueryWrapper<>();
                    teacherWrapper.eq(Teacher::getUserId, userId);
                    teacherMapper.delete(teacherWrapper);
                    break;
                    
                case "COMPANY":
                    // 删除企业信息
                    LambdaQueryWrapper<Company> companyWrapper = new LambdaQueryWrapper<>();
                    companyWrapper.eq(Company::getUserId, userId);
                    companyMapper.delete(companyWrapper);
                    break;
                    
                default:
                    // ADMIN角色没有info表
                    break;
            }
        } catch (Exception e) {
            throw new RuntimeException("删除用户信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 封禁/解封用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void banUser(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setStatus(status);
            userMapper.updateById(user);
        }
    }
    
    /**
     * 分页查询用户
     */
    public PageResult<UserVO> listUsers(Integer current, Integer size, String keyword, String roleCode) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                   .or().like(User::getRealName, keyword)
                   .or().like(User::getEmail, keyword));
        }
        
        if (roleCode != null && !roleCode.isEmpty()) {
            // 根据角色过滤
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(Role::getRoleCode, roleCode);
            Role role = roleMapper.selectOne(roleWrapper);
            
            if (role != null) {
                LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
                urWrapper.eq(UserRole::getRoleId, role.getId());
                java.util.List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);
                
                if (!userRoles.isEmpty()) {
                    java.util.List<Long> userIds = new java.util.ArrayList<>();
                    for (UserRole ur : userRoles) {
                        userIds.add(ur.getUserId());
                    }
                    wrapper.in(User::getId, userIds);
                } else {
                    // 如果没有该角色的用户，返回空结果
                    return new PageResult<>(0L, new java.util.ArrayList<>(), (long)current, (long)size);
                }
            }
        }
        
        Page<User> result = userMapper.selectPage(page, wrapper);
        
        // 转换为UserVO并填充角色信息
        java.util.List<UserVO> userVOList = new java.util.ArrayList<>();
        for (User user : result.getRecords()) {
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            
            // 查询用户角色
            LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
            urWrapper.eq(UserRole::getUserId, user.getId());
            UserRole userRole = userRoleMapper.selectOne(urWrapper);
            
            if (userRole != null) {
                Role role = roleMapper.selectById(userRole.getRoleId());
                if (role != null) {
                    userVO.setRoleCode(role.getRoleCode());
                    userVO.setRoleName(role.getRoleName());
                }
            }
            
            userVOList.add(userVO);
        }
        
        return new PageResult<>(result.getTotal(), userVOList, result.getCurrent(), result.getSize());
    }
    
    /**
     * 获取用户详情
     */
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }
    
    /**
     * 获取当前登录用户
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("未登录");
        }
        
        String username = authentication.getName();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 清除密码字段
        user.setPassword(null);
        return user;
    }
    
    /**
     * 获取当前用户完整信息（包含角色相关的详细信息）
     */
    public com.xuesheng.shixi.vo.UserProfileVO getCurrentUserProfile() {
        User user = getCurrentUser();
        com.xuesheng.shixi.vo.UserProfileVO profileVO = new com.xuesheng.shixi.vo.UserProfileVO();
        
        // 复制基本信息
        profileVO.setId(user.getId());
        profileVO.setUsername(user.getUsername());
        profileVO.setRealName(user.getRealName());
        profileVO.setPhone(user.getPhone());
        profileVO.setEmail(user.getEmail());
        profileVO.setCreateTime(user.getCreateTime());
        
        // 获取角色信息
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, user.getId());
        UserRole userRole = userRoleMapper.selectOne(urWrapper);
        
        if (userRole != null) {
            Role role = roleMapper.selectById(userRole.getRoleId());
            if (role != null) {
                profileVO.setRoleCode(role.getRoleCode());
                profileVO.setRoleName(role.getRoleName());
                
                // 根据角色加载详细信息
                switch (role.getRoleCode()) {
                    case "STUDENT":
                        loadStudentInfo(user.getId(), profileVO);
                        break;
                    case "TEACHER":
                        loadTeacherInfo(user.getId(), profileVO);
                        break;
                    case "COMPANY":
                        loadCompanyInfo(user.getId(), profileVO);
                        break;
                }
            }
        }
        
        return profileVO;
    }
    
    /**
     * 加载学生详细信息
     */
    private void loadStudentInfo(Long userId, com.xuesheng.shixi.vo.UserProfileVO profileVO) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        Student student = studentMapper.selectOne(wrapper);
        
        if (student != null) {
            profileVO.setStudentId(student.getId());
            profileVO.setStudentNo(student.getStudentNo());
            profileVO.setMajor(student.getMajor());
            profileVO.setClassName(student.getClassName());
            profileVO.setGrade(student.getGrade());
            profileVO.setTeacherId(student.getTeacherId());
            
            // 获取导师详细信息
            if (student.getTeacherId() != null) {
                Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                if (teacher != null) {
                    // 设置导师基本信息
                    profileVO.setTitle(teacher.getTitle());
                    profileVO.setDepartment(teacher.getDepartment());
                    profileVO.setExpertise(teacher.getExpertise());
                    
                    // 获取导师姓名
                    if (teacher.getUserId() != null) {
                        User teacherUser = userMapper.selectById(teacher.getUserId());
                        if (teacherUser != null) {
                            profileVO.setTeacherName(teacherUser.getRealName());
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 加载导师详细信息
     */
    private void loadTeacherInfo(Long userId, com.xuesheng.shixi.vo.UserProfileVO profileVO) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        Teacher teacher = teacherMapper.selectOne(wrapper);
        
        if (teacher != null) {
            profileVO.setTeacherInfoId(teacher.getId());
            profileVO.setTeacherNo(teacher.getTeacherNo());
            profileVO.setTitle(teacher.getTitle());
            profileVO.setDepartment(teacher.getDepartment());
            profileVO.setExpertise(teacher.getExpertise());
        }
    }
    
    /**
     * 加载企业详细信息
     */
    private void loadCompanyInfo(Long userId, com.xuesheng.shixi.vo.UserProfileVO profileVO) {
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Company::getUserId, userId);
        Company company = companyMapper.selectOne(wrapper);
        
        if (company != null) {
            profileVO.setCompanyId(company.getId());
            profileVO.setCompanyName(company.getCompanyName());
            profileVO.setCreditCode(company.getCreditCode());
            profileVO.setCompanyType(company.getCompanyType());
            profileVO.setIndustry(company.getIndustry());
            profileVO.setScale(company.getScale());
            profileVO.setAddress(company.getAddress());
        }
    }
    
    /**
     * 更新当前用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCurrentUserProfile(User user) {
        User currentUser = getCurrentUser();
        
        // 只允许更新部分字段
        currentUser.setRealName(user.getRealName());
        currentUser.setPhone(user.getPhone());
        currentUser.setEmail(user.getEmail());
        
        userMapper.updateById(currentUser);
    }
    
    /**
     * 修改当前用户密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(String oldPassword, String newPassword) {
        User currentUser = getCurrentUser();
        
        // 查询完整用户信息（包含密码）
        User userWithPassword = userMapper.selectById(currentUser.getId());
        
        // 验证原密码
        if (!PasswordUtils.matches(oldPassword, userWithPassword.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 更新新密码
        String encodedPassword = PasswordUtils.encode(newPassword);
        userWithPassword.setPassword(encodedPassword);
        userMapper.updateById(userWithPassword);
    }
}

