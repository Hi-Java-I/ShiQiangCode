package com.drstrong.health.eventcenter.feign.user;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.RecordBindSourceMqMsg;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.common.mq.WomenReachSendPartitionMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/19
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER, url = "${feign.url.user}")
public interface UserFeignClient {

    /**
     * 实名信息认证
     */
    @PostMapping(value = "/inner/mq/user/information/authentication")
    void realNameInformationAuthentication(@RequestBody AgentStatusInquiryMsg msg);

    /**
     * 签署协议
     */
    @PostMapping(value = "/inner/mq/user/signProtocol")
    void signProtocol(@RequestBody AgentStatusInquiryMsg msg);


    /**
     * 绑定记录
     */
    @PostMapping(value = "/inner/mq/user/bindRecord")
    void bindRecord(@RequestBody RecordBindSourceMqMsg msg);

    /**
     * 职业女性量表未填提醒
     */
    @PostMapping(value = "/inner/mq/user/professionalWomen/scale/reminder")
    void professionalWomenScaleReminder(@RequestBody ScaleReminderMqMsg msg);
    /**
     * 更年期量表未填提醒
     */
    @PostMapping(value = "/inner/mq/user/climacteric/scale/reminder")
    void climactericScaleReminder(@RequestBody ScaleReminderMqMsg msg);

    @PostMapping(value = "/inner/mq/user/activity/scale-record/remind")
    void activityScaleRecordRemind(@RequestBody ActivityScaleRecordRemindMqMsg msg);

    /**
     * 医生三方注册
     *
     * @param msg
     */
    @PostMapping(value = "/inner/mq/user/thirdRegister")
    void thirdRegister(@RequestBody ThirdPartyRegisterMqMsg msg);

    @PostMapping(value = "/inner/mq/user/activity/scale-record/sendGnqScaleResultToMsg")
    void sendGnqScaleResultToMsg(@RequestBody UserSendGnqScaleResultMqMsg msg);

    @PostMapping(value = "/inner/mq/user/activity/scale-record/updateScaleGnqResult")
    void updateScaleGnqResult(@RequestBody UpdatePatientScaleResultMqMsg msg);

    /**
     * 三方外部调用量表未填提醒
     */
    @PostMapping(value = "/inner/mq/user/third-party/scale/reminder")
    void thirdPartyScaleReminder(@RequestBody ThirdPartyScaleReminderMqMsg msg);

    /**
     * 发送女性协会-触达项目短信
     */
    @PostMapping(value = "/inner/mq/user/women/reach/sendMsg")
    void womenReachSendMsg(@RequestBody WomenReachSendPartitionMqMsg msg);
}
