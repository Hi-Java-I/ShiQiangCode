package com.naiterui.ehp.bs.cms.modules.sys.utils;

import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/11 15:23
 */
@Component
@Slf4j
public class EmailUtil {

    @Value("${strong.email.host:smtp.163.com}")
    private String host = "smtp.163.com";//邮件服务器的SMTP地址，可选，默认为smtp.<发件人邮箱后缀>
    @Value("${strong.email.port:25}")
    private int port = 25;// 邮件服务器的SMTP端口，可选，默认25,110,485
    @Value("${strong.email.from:molzhaovo@163.com}")
    private String from = "molzhaovo@163.com";//发件人（必须正确，否则发送失败）
    @Value("${strong.email.user:molzhaovo}")
    private String user = "molzhaovo";//用户名，默认为发件人邮箱前缀
    @Value("${strong.email.pass:QMPHUTACRVWGEIHA}")
    private String pass = "QMPHUTACRVWGEIHA";//密码（注意，某些邮箱需要为SMTP服务单独设置授权码)

    public MailAccount getMailCount() {
        MailAccount account = new MailAccount();
        account.setHost(host);
        account.setPort(port);
        account.setAuth(true);
        account.setFrom(from);
        account.setUser(user);
        account.setPass(pass);
        return account;
    }

    /**
     * 发送含有附件的邮件
     */
    public void sendEnclosureEmail(List<String> mailList, String subject, String content) {
        MailAccount account = getMailCount();

        try {
            MailUtil.send(account, mailList, subject, content, true);
        } catch (Exception e) {
            log.info("发送邮箱验证码错误 mailList:{}, content:{}", mailList, content, e);
        }
    }
}
