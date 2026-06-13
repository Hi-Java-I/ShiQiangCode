package cn.strong.letao.work.task.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.remote.api.model.producer.ProducerSendBatchDirectRequest;
import cn.strong.letao.work.order.constants.task.MqConstant;
import cn.strong.letao.work.order.constants.task.ScheduleTaskSourceTypeEnum;
import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.order.model.dto.RemindExtraInfoDTO;
import cn.strong.letao.work.order.model.dto.ReminderDTO;
import cn.strong.letao.work.task.dao.ScheduleRemindDao;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.ScheduleRemind;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.IScheduleRemindService;
import cn.strong.letao.work.task.service.IScheduleTaskService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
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
public class ScheduleRemindServiceImpl implements IScheduleRemindService {

    @Resource
    private ScheduleRemindDao scheduleRemindDao;

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private IScheduleTaskService scheduleTaskService;

    @Value("${strong.feign.letao-msg-center.url}")
    private String msgCenterUrl;

    @Value("${letao.msg.sendMsgPath:/inner/msg/producer/sendBatch}")
    private String sendMsgPath;

    @Value("${mq.prefix:}" + MqConstant.SCHEDULE_REMIND_TOPIC)
    private String scheduleRemindTopic;

    @Override
    public void deleteScheduleRemindsByTaskId(Long taskId) {
        List<Long> scheduleRemindIds = scheduleRemindDao.getIdListByTaskId(taskId);
        if (CollectionUtils.isEmpty(scheduleRemindIds)) {
            return;
        }
        // 删除对应的日程提醒记录
        scheduleRemindDao.removeByIds(scheduleRemindIds);
        // 删除对应的计划任务记录
        scheduleTaskDao.deleteBySourceTypeAndSourceIds(ScheduleTaskSourceTypeEnum.SCHEDULE_REMIND.getCode(), scheduleRemindIds);
    }

    @Override
    public void saveScheduleReminds(Long mainTaskId, Long operatorId, List<ReminderDTO> reminders) {
        List<ScheduleRemind> scheduleReminds = BeanUtil.copyToList(reminders, ScheduleRemind.class);
        scheduleReminds.forEach(scheduleRemind -> {
            scheduleRemind.setTaskId(mainTaskId);
            scheduleRemind.setCreatedBy(operatorId);
        });

        // 批量保存日程提醒
        scheduleRemindDao.saveBatch(scheduleReminds);

        // 批量保存计划任务
        List<ScheduleTask> scheduleTaskList = Lists.newArrayList();
        for (ScheduleRemind scheduleRemind : scheduleReminds) {
            ScheduleTask scheduleTask = new ScheduleTask();
            scheduleTask.setSourceType(ScheduleTaskSourceTypeEnum.SCHEDULE_REMIND.getCode()); // 日程提醒
            scheduleTask.setSourceId(scheduleRemind.getId());
            scheduleTask.setActionTime(scheduleRemind.getRemindTime());
            scheduleTask.setTaskStatus(ScheduleTaskStatusEnum.PENDING.getCode());
            scheduleTask.setCallbackUrl(msgCenterUrl + sendMsgPath);

            ProducerSendBatchDirectRequest msgRequest = new ProducerSendBatchDirectRequest();
            RemindExtraInfoDTO remindExtraInfoDTO = JsonUtils.parseObject(scheduleRemind.getExtraInfo(), RemindExtraInfoDTO.class);
            BeanUtil.copyProperties(remindExtraInfoDTO, msgRequest);
            msgRequest.setContent(scheduleRemind.getRemindContent());
            msgRequest.setOrgRootId(scheduleRemind.getOrgRootId());
            msgRequest.setProducerBizCode("REMIND_" + scheduleRemind.getId());

            String[] remindUserIdArr = scheduleRemind.getRemindUserIds().split(",\\s*");
            msgRequest.setReceiverUserIds(Arrays.stream(remindUserIdArr).map(Long::parseLong).collect(Collectors.toSet()));
            msgRequest.setOperatorId(scheduleRemind.getCreatedBy());
            scheduleTask.setBodyParams(JsonUtils.toJSONString(msgRequest));
            scheduleTask.setOrgRootId(scheduleRemind.getOrgRootId());
            scheduleTaskList.add(scheduleTask);
        }

        if (CollectionUtils.isNotEmpty(scheduleTaskList)) {
            scheduleTaskService.batchSave(scheduleTaskList, scheduleRemindTopic);
        }
    }
}
