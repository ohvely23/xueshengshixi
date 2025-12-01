# QQ邮箱配置说明

## 一、获取QQ邮箱授权码

### 1. 登录QQ邮箱
访问 https://mail.qq.com 并登录您的QQ邮箱

### 2. 开启SMTP服务
1. 点击顶部的 **设置** 按钮
2. 选择 **账户** 选项卡
3. 向下滚动找到 **POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV服务** 部分
4. 开启 **POP3/SMTP服务** 或 **IMAP/SMTP服务**（推荐IMAP）

### 3. 生成授权码
1. 点击 **生成授权码** 按钮
2. 根据提示发送短信到指定号码（用于验证身份）
3. 验证成功后，系统会显示一个16位的授权码
4. **重要：请立即复制并保存这个授权码！**
   - 格式类似：`abcd efgh ijkl mnop`
   - 这个授权码只显示一次，关闭后无法再次查看
   - 如果忘记，需要重新生成

## 二、修改配置文件

打开 `backend/src/main/resources/application.yml` 文件，找到邮件配置部分：

```yaml
spring:
  mail:
    host: smtp.qq.com
    port: 587
    username: your-qq-email@qq.com  # 改为您的QQ邮箱
    password: your-authorization-code  # 改为您的授权码（不是QQ密码！）
    default-encoding: UTF-8
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
            required: true
          socketFactory:
            class: javax.net.ssl.SSLSocketFactory
            port: 465
        debug: false
```

### 配置示例

假设：
- 您的QQ邮箱：`123456789@qq.com`
- 您的授权码：`abcdefghijklmnop`

那么配置应该是：

```yaml
spring:
  mail:
    host: smtp.qq.com
    port: 587
    username: 123456789@qq.com
    password: abcdefghijklmnop
    default-encoding: UTF-8
```

## 三、测试邮件发送

### 1. 重启后端服务
修改配置后需要重启Spring Boot应用

### 2. 测试场景
系统会在以下场景自动发送邮件：

**学生提交求职申请时：**
- 发送邮件给企业负责人
- 如果勾选"同时发送给导师"，也会发送邮件给导师

**企业更新申请状态时：**
- 发送面试通知邮件给学生（状态改为"面试通知"）
- 发送录用通知邮件给学生（状态改为"已录用"）
- 发送拒绝通知邮件给学生（状态改为"已拒绝"）

### 3. 查看邮件发送日志
如果邮件配置不正确，系统会在控制台打印错误信息。
如果邮件配置正确，会在控制台看到"邮件发送成功"的日志。

## 四、常见问题

### Q1: 提示"535 Login Fail"错误
**原因：** 授权码错误或未开启SMTP服务
**解决：** 
1. 确认已开启SMTP服务
2. 重新生成授权码
3. 确保授权码复制完整（16位，无空格）

### Q2: 提示"连接超时"错误
**原因：** 网络问题或端口被占用
**解决：**
1. 检查网络连接
2. 尝试更换端口（587或465）
3. 检查防火墙设置

### Q3: 邮件发送失败但不影响业务
**说明：** 系统设计为邮件发送失败不影响主业务流程
**处理：** 检查配置和网络，修复后重启即可

### Q4: 如何临时禁用邮件功能
**方法：** 将配置中的 `username` 和 `password` 留空或删除
```yaml
spring:
  mail:
    username: 
    password: 
```
系统会自动切换到"模拟发送"模式，只在控制台打印邮件内容。

## 五、安全建议

1. **不要将授权码提交到Git仓库**
   - 建议使用环境变量或配置文件加密
   - 在 `.gitignore` 中添加 `application-prod.yml`

2. **定期更换授权码**
   - 如果授权码泄露，立即重新生成

3. **使用专用邮箱**
   - 建议使用专门的邮箱用于系统发送，不要使用个人常用邮箱

## 六、其他邮箱配置

### 163邮箱
```yaml
spring:
  mail:
    host: smtp.163.com
    port: 465
    username: your-email@163.com
    password: your-authorization-code
```

### Gmail
```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password
```

### 企业邮箱
请咨询您的邮箱服务提供商获取SMTP配置信息。

