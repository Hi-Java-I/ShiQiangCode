package cn.strong.letao.work.task.message.product;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.push.mq.model.PushMqMsgRequest;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.task.config.LetaoPushConfig;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.task.config.MqConfig;
import cn.strong.springboot.rocketmq.component.RocketMqComponent;
import cn.strong.springboot.rocketmq.model.MessageProxy;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author 张敏
 * @date 2024-04-10 10:45
 */
@Component
@Slf4j
public class LetaoPushMqProduct {

    @Resource
    private MqConfig mqConfig;

    @Resource
    private LetaoPushConfig letaoPushConfig;

    @Resource
    private RocketMqComponent rocketMqComponent;


    public void sendAddTaskMq(Long userId, CommonUserInfo userInfo, Long taskInfoId, Long orgRootId, String appName, String contentName ,List<UrlDTO> userDTOList) {
        if(Strings.isBlank(contentName)){
            contentName = String.format("您有一条%s需要审批，请处理。", appName);
            if (Objects.nonNull(userInfo) && Strings.isNotBlank(userInfo.getUsername())) {
                String userName = userInfo.getUsername();
                contentName = String.format("您有一条%s提交的%s需要审批，请处理。", userName, appName);
            }
        }

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(TagTypeEnum.TODO.getCode(), taskInfoId, userDTOList);

        PushMqMsgRequest request = new PushMqMsgRequest();
        request.setUserId(userId);
        request.setOrgId(orgRootId);
        request.setBizId(taskInfoId);
        request.setBizType(PushMqMsgRequest.TASK_TYPE);
        request.setBizUrl(url);
        request.setTitle(appName);
        request.setContent(contentName);
        request.setBizCreateTime(System.currentTimeMillis());
        sendLetaoPushUpdate(request);
    }

    public void sendAddScheduleMq(Long userId, Long taskInfoId, Long orgRootId, String title) {
        String titleName = "日程";
        String url = letaoPushConfig.getLeotaoPushMessageUrl(TagTypeEnum.SCHEDULE.getCode(), taskInfoId);

        PushMqMsgRequest request = new PushMqMsgRequest();
        request.setUserId(userId);
        request.setOrgId(orgRootId);
        request.setBizId(taskInfoId);
        request.setBizType(PushMqMsgRequest.SCHEDULE_TYPE);
        request.setBizUrl(url);
        request.setTitle(titleName);
        request.setContent(title);
        request.setBizCreateTime(System.currentTimeMillis());
        sendLetaoPushUpdate(request);
    }

    public void sendLetaoPushUpdate(PushMqMsgRequest event) {
        MessageProxy userUpdateMessageProxy = MessageProxy.builder().isDoAction(false).count(1).topic(mqConfig.getLeotaoPushMessageTopic()).tag(mqConfig.getLeotaoPushMessageTag()).body(event).build();
        try {
            log.info("Component#sendOrgUserUpdate mq 发送数据成功 {}", JsonUtils.toJSONString(event));
            rocketMqComponent.asyncSend(userUpdateMessageProxy);
        } catch (Exception ex) {
            log.error("Component#sendOrgUserUpdate mq 发送数据失败 {},{}", JsonUtils.toJSONString(event), ex.getMessage());
        }
    }

}
