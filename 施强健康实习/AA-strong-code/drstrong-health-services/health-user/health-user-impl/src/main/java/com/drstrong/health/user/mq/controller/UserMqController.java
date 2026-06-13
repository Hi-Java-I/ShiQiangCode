package com.drstrong.health.user.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.RecordBindSourceMqMsg;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.common.mq.WomenReachSendPartitionMqMsg;
import com.drstrong.health.user.dto.request.activity.SendScaleResultMsgRequest;
import com.drstrong.health.user.entity.UcUserBindRecordEntity;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.mq.service.UserMqService;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import com.drstrong.health.user.service.ucenter.IUcUserBindRecordService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/user")
public class UserMqController {

    @Autowired
    private UserMqService userMqService;

    @Autowired
    private IUcUserBindRecordService ucenterUserBindRecordService;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;


    @Resource
    private IThirdPartyUserStatusService thirdPartyUserStatusService;

    /**
     * 实名信息认证
     */
    @PostMapping(value = "/information/authentication")
    public void realNameInformationAuthentication(@RequestBody AgentStatusInquiryMsg msg) {
        log.info("【{}】---【事件中心回调】---【实名信息认证】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userMqService.realNameInformationAuthentication(msg);
    }

    /**
     * 签署协议
     */
    @PostMapping(value = "/signProtocol")
    public void signProtocol(@RequestBody AgentStatusInquiryMsg msg) {
        log.info("【{}】---【事件中心回调】---【签署协议】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userMqService.signProtocol(msg);
    }


    /**
     * 绑定记录
     * @param msg
     */
    @PostMapping(value = "/bindRecord")
    public void bindRecord(@RequestBody RecordBindSourceMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【绑定记录】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        UcUserBindRecordEntity entity = new UcUserBindRecordEntity();
        entity.setBindUser(msg.getUcPatientId());
        entity.setBeBindUser(msg.getUcDoctorId());
        entity.setBindType(msg.getBindType());
        entity.setSource(msg.getSource());
        entity.setRemarks(msg.getUcDoctorId().toString());
        entity.setCreatedBy(msg.getUcPatientId());
        entity.setChangedBy(msg.getUcPatientId());
        if(UcUserSourceEnum.isCooperative(msg.getSource())){
            entity.setCooperationName(msg.getRemarks());
        }
        ucenterUserBindRecordService.save(entity);
    }

    /**
     * 职业女性量表未填提醒
     *
     * @param msg
     */
    @PostMapping(value = "/professionalWomen/scale/reminder")
    public void professionalWomenScaleReminder(@RequestBody ScaleReminderMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【职业女性量表未填提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.professionalWomenScaleReminder(msg);
    }
    /**
     * 更年期量表未填提醒
     *
     * @param msg
     */
    @PostMapping(value = "/climacteric/scale/reminder")
    public void climactericScaleReminder(@RequestBody ScaleReminderMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【更年期量表未填提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.climactericScaleReminder(msg);
    }

    /**
     * 量表记录填写提醒
     * @param msg
     * @return
     */
    @PostMapping("/activity/scale-record/remind")
    @ApiOperation(value = "量表记录填写提醒", notes = "量表记录填写提醒", httpMethod = "POST")
    public void activityScaleRecordRemind(@RequestBody ActivityScaleRecordRemindMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【量表未填提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.activityScaleRecordRemind(msg);
    }

    /**
     * 测试发送量表消息
     *
     * @param
     */
    @PostMapping(value = "/test/sendMsg")
    public void testScaleSendMsg(@RequestBody SendScaleResultMsgRequest request) {
        activityProjectRecordService.testScaleSendMsg(request);
    }

    /**
     * 医生三方注册
     *
     * @param msg
     */
    @PostMapping(value = "/thirdRegister")
    public void thirdRegister(@RequestBody ThirdPartyRegisterMqMsg msg){
        log.info("【{}】---【事件中心回调】---【医生三方注册】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        thirdPartyUserStatusService.thirdRegister(msg);
        log.info("【{}】---【消费成功】---【医生三方注册】", msg.getMessageId());
    }

    /**
     * 发送更年期结果消息
     * @param msg
     * @return
     */
    @PostMapping("/activity/scale-record/sendGnqScaleResultToMsg")
    @ApiOperation(value = "发送更年期结果消息", notes = "发送更年期结果消息", httpMethod = "POST")
    public void sendGnqScaleResultToMsg(@RequestBody UserSendGnqScaleResultMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【发送更年期结果消息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.sendGnqScaleResultToMsg(msg.getGroupType(),msg.getUcPatientId(),msg.getUcDoctorId(),msg.getScaleRecordId(),msg.getProjectCode());
    }

    /**
     * 患者名称修改，更新更年期量表初始化数据
     * @param msg
     * @return
     */
    @PostMapping("/activity/scale-record/updateScaleGnqResult")
    @ApiOperation(value = "患者名称修改，更新更年期量表初始化数据", notes = "患者名称修改，更新更年期量表初始化数据", httpMethod = "POST")
    public void updateScaleGnqResult(@RequestBody UpdatePatientScaleResultMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【患者名称修改，更新更年期量表初始化数据】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.updateScaleGnqResult(msg);
        log.info("【{}】---【消费成功】---【患者名称修改，更新更年期量表初始化数据】", msg.getMessageId());
    }

    /**
     * 三方外部调用量表未填提醒
     *
     * @param msg
     */
    @PostMapping(value = "/third-party/scale/reminder")
    public void thirdPartyScaleReminder(@RequestBody ThirdPartyScaleReminderMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【三方外部调用量表未填提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.thirdPartyScaleReminder(msg);
    }

    /**
     * 三方外部调用量表未填提醒
     *
     * @param msg
     */
    @PostMapping(value = "/women/reach/sendMsg")
    public void womenReachSendMsg(@RequestBody WomenReachSendPartitionMqMsg msg) {
        log.info("【{}】---【事件中心回调】---【实际发送女性协会-触达项目短信】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        activityProjectRecordService.womenReachSendMsg(msg);
    }
}
