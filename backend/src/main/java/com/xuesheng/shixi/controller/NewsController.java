package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.News;
import com.xuesheng.shixi.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 新闻控制器
 */
@RestController
@RequestMapping("/news")
public class NewsController {
    
    @Autowired
    private NewsService newsService;
    
    /**
     * 发布新闻（导师）
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> createNews(@RequestBody News news, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            news.setPublisherId(userId);
            newsService.createNews(news);
            return Result.success("新闻发布成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新新闻
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<Void> updateNews(@PathVariable Long id, @RequestBody News news, HttpServletRequest request) {
        try {
            news.setId(id);
            // 不允许修改发布者
            news.setPublisherId(null);
            newsService.updateNews(news);
            return Result.success("新闻更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除新闻
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<Void> deleteNews(@PathVariable Long id) {
        try {
            newsService.deleteNews(id);
            return Result.success("新闻已删除");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取新闻详情
     */
    @GetMapping("/{id}")
    public Result<News> getNewsById(@PathVariable Long id) {
        try {
            News news = newsService.getNewsById(id);
            return Result.success(news);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询新闻
     */
    @GetMapping
    public Result<PageResult<News>> listNews(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer newsType,
            @RequestParam(required = false) Long publisherId,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            PageResult<News> result = newsService.listNews(current, size, newsType, publisherId, status, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

