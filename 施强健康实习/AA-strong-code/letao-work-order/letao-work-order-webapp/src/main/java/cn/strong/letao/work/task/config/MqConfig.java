package cn.strong.letao.work.task.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author 张敏
 * @date 2024-04-10 10:48
 */
@Configuration
@Data
public class MqConfig {

    /**
     * 给业务线
     */
    @Value("${mq.letao.push.message.topic:letao_push_topic}")
    public String leotaoPushMessageTopic;

    /**
     * 当前机构用户缓存变更
     */
    @Value("${mq.letao.push.message.tag:letao_push_tag}")
    public String leotaoPushMessageTag ;

}
