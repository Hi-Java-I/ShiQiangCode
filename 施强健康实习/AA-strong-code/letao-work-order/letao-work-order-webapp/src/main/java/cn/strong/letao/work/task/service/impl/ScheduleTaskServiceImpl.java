package cn.strong.letao.work.task.service.impl;

import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.IScheduleTaskService;
import cn.strong.spring.boot.mq.rocket.delay.producer.DelayMqProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.common.message.Message;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 计划任务表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Slf4j
@Service
public class ScheduleTaskServiceImpl implements IScheduleTaskService {

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private DelayMqProducer delayMqProducer;

    @Override
    public void batchSave(List<ScheduleTask> scheduleTasks, String topic) {
        scheduleTaskDao.saveBatch(scheduleTasks);

        List<ScheduleTask> pendingScheduleTasks = scheduleTasks.stream()
                .filter(smsTask -> smsTask.getActionTime().compareTo(LocalDateTime.now().plusMinutes(70)) < 0)
                .collect(Collectors.toList());
        pendingScheduleTasks.forEach(scheduleTask -> prepareScheduleTaskAndToMq(scheduleTask, topic));
    }

    @Override
    public void prepareScheduleTaskAndToMq(ScheduleTask scheduleTask, String topic) {
        Long scheduleTaskId = scheduleTask.getId();
        if (scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.DOING.getCode(), null)) {
            byte[] body = Objects.toString(scheduleTaskId).getBytes();

            Message message = new Message(topic, null, body);
            LocalDateTime actionTime = scheduleTask.getActionTime();
            log.info("prepareScheduleTaskAndToMq topic={}, scheduleTaskId={}, sendTime={}", topic, scheduleTaskId, actionTime);
            SendResult sendResult = delayMqProducer.sendDelay(message, actionTime);
            if (!sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
                log.error("prepareScheduleTaskAndToMq发送失败, topic={}, sendResult={}, scheduleTaskId={}", topic, sendResult, scheduleTaskId);
            }
        }
    }
}
