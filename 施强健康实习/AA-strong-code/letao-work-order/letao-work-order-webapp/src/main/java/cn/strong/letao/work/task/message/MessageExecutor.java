package cn.strong.letao.work.task.message;

import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.service.ITaskMessageService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 任务创建消息处理类（不同的业务系统可能发送的内容都不同，可以作为数据库配置，对不同的业务系统进行拓展）
 * @author szz
 * @date 2023/4/4 16:36
 */
@Component
@Slf4j
public class MessageExecutor {
    @Resource
    private ITaskMessageService taskMessageService;

    public void execute(TaskEventMessage message) {
        //  对接消息中心的发送消息API，考虑在发送之前保存消息记录，消息发送记录表：task_msg_relation
        try {
            log.info("task_message doing");
            sendMessageIfNeed(message);
        } catch (Exception e) {
            log.error("消息发送异常，param:{}", JSON.toJSONString(message), e);
        }
    }

    private void sendMessageIfNeed(TaskEventMessage message) {
        if(Objects.nonNull(message.getMessageInfoDTO())) {
            taskMessageService.sendMessageByRole(message.getTaskEventEnum(), message, message.getMessageInfoDTO());
        }
    }
}
