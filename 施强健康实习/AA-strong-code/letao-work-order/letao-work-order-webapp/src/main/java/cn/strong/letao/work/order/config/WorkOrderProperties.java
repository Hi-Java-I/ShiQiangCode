package cn.strong.letao.work.order.config;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/18 16:50.
 */
@Configuration
@ConfigurationProperties(prefix = "letao.work.order.private-chat")
@Data
public class WorkOrderProperties {

    /**
     * 展示消息数量限制
     */
    private int showMessageLimit = 5;
    /**
     * BD私聊回复工单的优先级
     */
    private WorkOrderPriority bdReplyPriority = WorkOrderPriority.NORMAL;

    /**
     * 医助跟进工单
     */
    private WorkOrderPriority daFollowPriority = WorkOrderPriority.NORMAL;

    /**
     * BD管理抄送工单
     */
    private WorkOrderPriority bdManagerCcPriority = WorkOrderPriority.HIGH;

    /**
     * 工单标题模板
     */
    private ContentTemplate contentTemplate = new ContentTemplate();

    /**
     * 对接token
     */
    private String interfaceWithAccessToken = "";

    /**
     * 失败事件重试上限
     */
    private int failEventRetryLimit = 100;

    /**
     * mq消费信息缓存时间
     */
    private int signMqConsumerCacheSeconds = 60 * 60 * 24;
    private int signEventCreateCacheSeconds = 60 * 60;

    @Data
    public static class ContentTemplate {
        /**
         * 抄送工单标题的模板
         */
        private String replyTitleTemplate = "“%s”（患者)";
        private String ccTitleTemplate = "“%s”（BD）抄送工单";
        private String followTitleTemplate = "“%s”（患者）跟进工单";

        private String noNameReplyTitleTemplate = "患者";
        private String noNameCcTitleTemplate = "BD抄送工单";
        private String noNameFollowTitleTemplate = "患者跟进工单";
        private String followupReminderTitleTemplate = "“%s”医生复诊提醒工单";
    }

}
