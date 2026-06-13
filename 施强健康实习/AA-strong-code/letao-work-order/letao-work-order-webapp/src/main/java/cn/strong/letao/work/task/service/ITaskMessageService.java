package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.model.dto.MessageInfoDTO;
import cn.strong.letao.work.task.pojo.TaskEventMessage;

public interface ITaskMessageService {
    void deleteMessageByRole(TaskEventEnum taskEventEnum, TaskEventMessage req);

    void updateMessageByRole(TaskEventEnum taskEventEnum, TaskEventMessage req);

    void sendMessageByRole(TaskEventEnum eventEnum, TaskEventMessage taskBody, MessageInfoDTO messageInfoDTO);
}
