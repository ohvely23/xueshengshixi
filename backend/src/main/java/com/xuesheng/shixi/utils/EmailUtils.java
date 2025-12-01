package com.xuesheng.shixi.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 邮件发送工具类
 */
@Component
public class EmailUtils {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:}")
    private String from;
    
    /**
     * 发送简单文本邮件
     */
    public void sendSimpleEmail(String to, String subject, String content) {
        if (mailSender == null) {
            System.out.println("邮件服务未配置，模拟发送邮件：");
            System.out.println("收件人：" + to);
            System.out.println("主题：" + subject);
            System.out.println("内容：" + content);
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("邮件发送失败：" + e.getMessage());
        }
    }
    
    /**
     * 发送求职申请通知邮件（给企业）
     */
    public void sendApplicationNotification(String companyEmail, String studentName, String positionName) {
        String subject = "新的求职申请通知";
        String content = String.format(
            "您好！\n\n" +
            "学生 %s 申请了贵公司的 %s 岗位。\n" +
            "请登录系统查看详细信息。\n\n" +
            "实习管理系统",
            studentName, positionName
        );
        sendSimpleEmail(companyEmail, subject, content);
    }
    
    /**
     * 发送求职申请通知邮件（给导师）
     */
    public void sendApplicationNotificationToTeacher(String teacherEmail, String studentName, String positionName, String companyName) {
        String subject = "学生求职申请通知";
        String content = String.format(
            "您好！\n\n" +
            "您的学生 %s 申请了 %s 公司的 %s 岗位。\n" +
            "请登录系统查看详细信息。\n\n" +
            "实习管理系统",
            studentName, companyName, positionName
        );
        sendSimpleEmail(teacherEmail, subject, content);
    }
    
    /**
     * 发送面试通知邮件（给学生）
     */
    public void sendInterviewNotification(String studentEmail, String companyName, String positionName, String feedback) {
        String subject = "面试通知";
        String content = String.format(
            "您好！\n\n" +
            "恭喜您！%s 公司邀请您参加 %s 岗位的面试。\n\n" +
            "企业反馈：%s\n\n" +
            "请及时查看系统消息并做好准备。\n\n" +
            "实习管理系统",
            companyName, positionName, feedback != null ? feedback : "请登录系统查看详情"
        );
        sendSimpleEmail(studentEmail, subject, content);
    }
    
    /**
     * 发送录用通知邮件（给学生）
     */
    public void sendOfferNotification(String studentEmail, String companyName, String positionName, String feedback) {
        String subject = "录用通知";
        String content = String.format(
            "您好！\n\n" +
            "恭喜您！%s 公司决定录用您为 %s 岗位实习生。\n\n" +
            "企业反馈：%s\n\n" +
            "请登录系统查看详细信息并开始您的实习之旅。\n\n" +
            "实习管理系统",
            companyName, positionName, feedback != null ? feedback : "请登录系统查看详情"
        );
        sendSimpleEmail(studentEmail, subject, content);
    }
    
    /**
     * 发送拒绝通知邮件（给学生）
     */
    public void sendRejectionNotification(String studentEmail, String companyName, String positionName, String feedback) {
        String subject = "求职申请结果通知";
        String content = String.format(
            "您好！\n\n" +
            "感谢您申请 %s 公司的 %s 岗位。\n" +
            "经过慎重考虑，我们决定选择其他候选人。\n\n" +
            "企业反馈：%s\n\n" +
            "祝您求职顺利！\n\n" +
            "实习管理系统",
            companyName, positionName, feedback != null ? feedback : "继续努力，相信您会找到合适的机会"
        );
        sendSimpleEmail(studentEmail, subject, content);
    }
    
    /**
     * 发送申请状态更新通知邮件（给导师）
     */
    public void sendApplicationStatusUpdateToTeacher(String teacherEmail, String studentName, 
                                                      String companyName, String positionName, 
                                                      String statusText, String feedback) {
        String subject = "学生求职申请状态更新";
        String content = String.format(
            "您好！\n\n" +
            "您的学生 %s 在 %s 公司 %s 岗位的求职申请状态已更新为：%s\n\n" +
            "企业反馈：%s\n\n" +
            "请登录系统查看详细信息。\n\n" +
            "实习管理系统",
            studentName, companyName, positionName, statusText,
            feedback != null && !feedback.isEmpty() ? feedback : "暂无"
        );
        sendSimpleEmail(teacherEmail, subject, content);
    }
}

