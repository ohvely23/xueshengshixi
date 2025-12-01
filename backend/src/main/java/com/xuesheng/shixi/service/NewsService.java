package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.entity.News;
import com.xuesheng.shixi.entity.Student;
import com.xuesheng.shixi.entity.Teacher;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.NewsMapper;
import com.xuesheng.shixi.mapper.StudentMapper;
import com.xuesheng.shixi.mapper.TeacherMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 新闻服务
 */
@Slf4j
@Service
public class NewsService {
    
    @Autowired
    private NewsMapper newsMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private com.xuesheng.shixi.mapper.RoleMapper roleMapper;
    
    @Autowired
    private com.xuesheng.shixi.mapper.UserRoleMapper userRoleMapper;
    
    /**
     * 发布新闻
     */
    @Transactional(rollbackFor = Exception.class)
    public void createNews(News news) {
        news.setViewCount(0);
        newsMapper.insert(news);
    }
    
    /**
     * 更新新闻
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateNews(News news) {
        LambdaUpdateWrapper<News> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(News::getId, news.getId());
        
        // 只更新非空字段
        if (news.getTitle() != null) {
            updateWrapper.set(News::getTitle, news.getTitle());
        }
        if (news.getContent() != null) {
            updateWrapper.set(News::getContent, news.getContent());
        }
        if (news.getNewsType() != null) {
            updateWrapper.set(News::getNewsType, news.getNewsType());
        }
        if (news.getStatus() != null) {
            updateWrapper.set(News::getStatus, news.getStatus());
        }
        
        newsMapper.update(null, updateWrapper);
    }
    
    /**
     * 删除新闻
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(Long newsId) {
        newsMapper.deleteById(newsId);
    }
    
    /**
     * 增加浏览次数
     */
    @Transactional(rollbackFor = Exception.class)
    public void increaseViewCount(Long newsId) {
        News news = newsMapper.selectById(newsId);
        if (news != null) {
            news.setViewCount(news.getViewCount() + 1);
            newsMapper.updateById(news);
        }
    }
    
    /**
     * 获取新闻详情
     */
    public News getNewsById(Long newsId) {
        News news = newsMapper.selectById(newsId);
        if (news != null) {
            increaseViewCount(newsId);
        }
        return news;
    }
    
    /**
     * 分页查询新闻
     * @param userId 当前登录用户ID，用于学生权限过滤
     */
    public PageResult<News> listNews(Integer current, Integer size, 
                                      Integer newsType, Long publisherId, Integer status, Long userId) {
        Page<News> page = new Page<>(current, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        
        if (newsType != null) {
            wrapper.eq(News::getNewsType, newsType);
        }
        
        if (publisherId != null) {
            wrapper.eq(News::getPublisherId, publisherId);
        }
        
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        } else {
            // 默认只显示已发布的
            wrapper.eq(News::getStatus, 1);
        }
        
        // 如果是学生，只能看到自己导师发布的新闻和管理员发布的新闻
        if (userId != null) {
            // 查询当前用户是否是学生
            LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
            studentWrapper.eq(Student::getUserId, userId);
            Student student = studentMapper.selectOne(studentWrapper);
            
            if (student != null) {
                log.debug("学生查询新闻 - studentId: {}, teacherId: {}", student.getId(), student.getTeacherId());
                
                // 获取管理员角色的所有用户ID
                List<Long> allowedPublisherIds = new ArrayList<>();
                
                // 1. 添加管理员用户ID
                LambdaQueryWrapper<com.xuesheng.shixi.entity.Role> roleWrapper = new LambdaQueryWrapper<>();
                roleWrapper.eq(com.xuesheng.shixi.entity.Role::getRoleCode, "ADMIN");
                com.xuesheng.shixi.entity.Role adminRole = roleMapper.selectOne(roleWrapper);
                
                if (adminRole != null) {
                    LambdaQueryWrapper<com.xuesheng.shixi.entity.UserRole> urWrapper = new LambdaQueryWrapper<>();
                    urWrapper.eq(com.xuesheng.shixi.entity.UserRole::getRoleId, adminRole.getId());
                    List<com.xuesheng.shixi.entity.UserRole> adminUserRoles = userRoleMapper.selectList(urWrapper);
                    for (com.xuesheng.shixi.entity.UserRole ur : adminUserRoles) {
                        allowedPublisherIds.add(ur.getUserId());
                    }
                    log.debug("管理员用户ID列表: {}", allowedPublisherIds);
                }
                
                // 2. 添加导师用户ID
                if (student.getTeacherId() != null) {
                    Teacher teacher = teacherMapper.selectById(student.getTeacherId());
                    if (teacher != null && teacher.getUserId() != null) {
                        allowedPublisherIds.add(teacher.getUserId());
                        log.debug("导师userId: {}", teacher.getUserId());
                    }
                }
                
                if (!allowedPublisherIds.isEmpty()) {
                    // 只显示管理员和导师发布的新闻
                    wrapper.in(News::getPublisherId, allowedPublisherIds);
                } else {
                    // 如果没有可见的发布者，返回空列表
                    log.warn("学生 {} 没有可见的新闻发布者", student.getId());
                    return new PageResult<>(0L, new ArrayList<>(), (long)current, (long)size);
                }
            }
        }
        
        wrapper.orderByDesc(News::getCreateTime);
        
        Page<News> result = newsMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }
}

