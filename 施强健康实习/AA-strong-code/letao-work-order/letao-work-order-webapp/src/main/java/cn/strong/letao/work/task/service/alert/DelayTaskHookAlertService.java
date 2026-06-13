package cn.strong.letao.work.task.service.alert;

import cn.strong.springboot.alert.base.NoticeConfig;
import cn.strong.springboot.alert.base.NoticeMessage;
import cn.strong.springboot.alert.core.impl.WorkWechatMarkdownAlertNotice;
import cn.strong.springboot.alert.core.impl.error.WorkWechatMarkdownErrorAlertNotice;
import cn.strong.springboot.exception.configuration.ErrorAlertProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/18 15:34
 */
@Service
public class DelayTaskHookAlertService {

    @Value("${delay.task.hook.token}")
    private String token;

    @Value("${spring.application.name:unknown}")
    private String appName;

    @Resource
    private ErrorAlertProperties errorAlertProperties;

    public void send(String message, String error) {
        NoticeConfig noticeConfig = new NoticeConfig();
        noticeConfig.setEnable(true);
        noticeConfig.setUrl(WorkWechatMarkdownAlertNotice.URL);
        noticeConfig.setToken(token);

        WorkWechatMarkdownErrorAlertNotice alertNotice = new WorkWechatMarkdownErrorAlertNotice(noticeConfig);

        NoticeMessage noticeMessage = new NoticeMessage();
        noticeMessage.setAppName(appName);
        noticeMessage.setEnv(errorAlertProperties.getEnv());
        noticeMessage.setTime(LocalDateTime.now());
        noticeMessage.setError(error);
        noticeMessage.setMessage(message);
        alertNotice.send(noticeMessage);
    }
}
