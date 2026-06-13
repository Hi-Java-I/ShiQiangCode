package com.naiterui.ehp.bs.cms.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Message.RecipientType;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;
import java.io.File;
import java.util.Properties;

/**
 * 邮件发送工具类
 *
 * @author mudou
 * @since 2.6.5
 */
public class MailUtils {

    /**
     * 日志对象：<code>LOGGER</code>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(MailUtils.class);

    // 配置发件邮箱配置
    /**
     * 服务器：<code>SMTP_HOST_NAME</code>
     */
    private static final String SMTP_HOST_NAME = "smtp.mxhichina.com";

    /**
     * 施强邮箱
     */
    private static final String SQ_SMTP_HOST_NAME = "smtp.cnstrong.cn";
    /**
     * 施强ADDRESS
     */
    private static final String SQ_EMAIL_FROM_ADDRESS = "sqhuihui@cnstrong.cn";

    /**
     * 施强PASSWORD
     */
    private static final String SQ_EMAIL_FROM_PASSWORD = "Strong0430";
    
    /**
     * 端口：<code>SMTP_PORT</code>
     */
    private static final String SMTP_PORT = "25";
    /**
     * 邮箱：<code>EMAIL_FROM_ADDRESS</code>
     */
    private static final String EMAIL_FROM_ADDRESS = "syslog@netrain.com";
    /**
     * 密码：<code>EMAIL_FROM_PASSWORD</code>
     */
    private static final String EMAIL_FROM_PASSWORD = "syslog@123";

    /**
     * 发送邮件的方法
     * MailUtils.sendMail()
     *
     * @param targets 收件方
     * @param content 正文
     * @param subject 主题
     * @param files   附件
     *
     * @Author mudou
     * @Date 2016年11月28日
     * @since 2.6.5
     */
    public static void sendMail(String[] targets, String content, String subject, String[] files) {

        sendMail(targets, content, subject, files, null);

    }

    /**
     * 发送邮件(添加抄送人)
     *
     * @param targets    收件方
     * @param content    正文
     * @param subject    主题
     * @param files      附件
     * @param carbonCopy 抄送人
     */
    public static void sendMail(String[] targets, String content, String subject, String[] files, String[] carbonCopy) {
        Properties props = new Properties();
        props.put("mail.smtp.host", SMTP_HOST_NAME);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.socketFactory.port", SMTP_PORT);

        // 认证
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM_ADDRESS, EMAIL_FROM_PASSWORD);
            }
        });

        // 构建邮件
        Message message = new MimeMessage(session);
        try {
            InternetAddress addressFrom = new InternetAddress(EMAIL_FROM_ADDRESS);
            addressFrom.setPersonal("互联网医院医生系统邮箱");
            message.setFrom(addressFrom);

            // 收件人
            if (null != targets) {
                for (String tempTarget : targets) {
                    // 设置收件人
                    message.addRecipient(RecipientType.TO, new InternetAddress(tempTarget));
                }
            }

            // 设置抄送人
            if (carbonCopy != null) {
                for (String temp : carbonCopy) {
                    message.addRecipient(RecipientType.CC, new InternetAddress(temp));
                }
            }

            // 主题
            message.setSubject(subject);

            // 邮件正文body
            MimeMultipart partList = new MimeMultipart();
            // 文本  把邮件的内容设置为多部件的集合对象
            message.setContent(partList);
            MimeBodyPart part1 = new MimeBodyPart();
            part1.setContent(content, "text/html;charset=utf-8");
            partList.addBodyPart(part1);

            // 附件
            if (null != files) {
                for (String tempFile : files) {
                    MimeBodyPart part2 = new MimeBodyPart();
                    part2.attachFile(new File(tempFile));
                    part2.setFileName(MimeUtility.encodeText(tempFile.substring(tempFile.lastIndexOf("/") + 1, tempFile.length())));
                    partList.addBodyPart(part2);
                }
            }
            Transport.send(message);

        } catch (Exception e) {
            LOGGER.error("Email send fail ; params : targets ={},content = {},subject = {},files = {}", targets, content, subject, files, e);
        }
    }
    
    /**
     * 施强发送邮件的方法
     * MailUtils.sendMail()
     *
     * @param targets 收件方
     * @param content 正文
     * @param subject 主题
     * @param files   附件
     *
     * @Author mudou
     * @Date 2016年11月28日
     * @since 2.6.5
     */
    public static void sqSendMail(String[] targets, String content, String subject, String[] files) {
    	if (targets != null) {
    		for (String target : targets) {
    			sqSendMail(new String[] {target}, content, subject, files, null);
    		}
    	}
    }
    
    /**
     * 施强发送邮件(添加抄送人)
     *
     * @param targets    收件方
     * @param content    正文
     * @param subject    主题
     * @param files      附件
     * @param carbonCopy 抄送人
     */
    public static void sqSendMail(String[] targets, String content, String subject, String[] files, String[] carbonCopy) {
        Properties props = new Properties();
        props.put("mail.smtp.host", SQ_SMTP_HOST_NAME);
        props.put("mail.smtp.auth", "true");

        // 认证
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SQ_EMAIL_FROM_ADDRESS, SQ_EMAIL_FROM_PASSWORD);
            }
        });

        // 构建邮件
        Message message = new MimeMessage(session);
        try {
            InternetAddress addressFrom = new InternetAddress(SQ_EMAIL_FROM_ADDRESS);
            addressFrom.setPersonal("回回健康平台");
            message.setFrom(addressFrom);

            // 设置收件人
            if (targets != null) {
            	for (String target : targets) {
            		message.addRecipient(RecipientType.TO, new InternetAddress(target));
            	}
            }

            // 设置抄送人
            if (carbonCopy != null) {
                for (String temp : carbonCopy) {
                    message.addRecipient(RecipientType.CC, new InternetAddress(temp));
                }
            }

            // 主题
            message.setSubject(subject);

            // 邮件正文body
            MimeMultipart partList = new MimeMultipart();
            // 文本  把邮件的内容设置为多部件的集合对象
            message.setContent(partList);
            MimeBodyPart part1 = new MimeBodyPart();
            part1.setContent(content, "text/html;charset=utf-8");
            partList.addBodyPart(part1);

            // 附件
            if (null != files) {
                for (String tempFile : files) {
                    MimeBodyPart part2 = new MimeBodyPart();
                    part2.attachFile(new File(tempFile));
                    part2.setFileName(MimeUtility.encodeText(tempFile.substring(tempFile.lastIndexOf("/") + 1, tempFile.length())));
                    partList.addBodyPart(part2);
                }
            }
            Transport.send(message);

        } catch (Exception e) {
            LOGGER.error("Email send fail ; params : targets={}, content={}, subject={}, files={}", targets, content, subject, files, e);
        }
    }

}