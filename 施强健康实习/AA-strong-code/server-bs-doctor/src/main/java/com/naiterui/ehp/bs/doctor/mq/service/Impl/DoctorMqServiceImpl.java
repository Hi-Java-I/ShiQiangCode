package com.naiterui.ehp.bs.doctor.mq.service.Impl;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;
import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dao.ISurveySendDao;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.fegin.EmrFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mq.service.DoctorMqService;
import com.naiterui.ehp.bs.doctor.service.PatientCaseInfoService;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Service
public class DoctorMqServiceImpl implements DoctorMqService {

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private ISurveySendDao surveySendDao;

    @Autowired
    private EmrFeignClient emrFeignClient;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Resource
    private PatientCaseInfoService patientCaseInfoService;

    @Value("${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @SneakyThrows
    @Override
    public void curativeEffect(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("topic:topId_doctor_assistant_work_order,tag : tagId_judge_efficacy_tracking consultMqMsg:{}", doctorAssistantMqMsg);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date endDate = sdf.parse(doctorAssistantMqMsg.getAlternateField());
        Date dateNow = new Date();
        if ((dateNow.compareTo(endDate)) < 0) {
            //如果当前延时消费时间比周期时间小，则重新发送延时消息，否则，发送生成工单请求
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_efficacy_tracking",
                    MqDelayLevelEnum._24_HOUR.getDelayLevel(), doctorAssistantMqMsg);
            log.info("判断是否为用药周期结束，{}", doctorAssistantMqMsg);
        } else {
            //添加处方的医生和患者id
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate",
                    MqDelayLevelEnum._24_HOUR.getDelayLevel(), doctorAssistantMqMsg);
            log.info("用药周期结束后24h  完成发送疗效跟踪表{}", doctorAssistantMqMsg);
        }
    }

    @SneakyThrows
    @Override
    public void expireVisit(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("topic:topId_doctor_assistant_work_order,tag : tagId_judge_expire_patient_visit consultMqMsg:{}", doctorAssistantMqMsg);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date endDate = sdf.parse(doctorAssistantMqMsg.getAlternateField());
        Date dateNow = new Date();
        if ((dateNow.compareTo(endDate)) < 0) {
            //如果当前延时消费时间比周期时间小，则重新发送延时消息，否则，发送生成工单请求
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_expire_patient_visit",
                    MqDelayLevelEnum._24_HOUR.getDelayLevel(), doctorAssistantMqMsg);
            log.info("判断是否为用药周期结束，{}", doctorAssistantMqMsg);
        } else {
            //添加处方的医生和患者id
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_expire",
                    0, doctorAssistantMqMsg);
            log.info("用药周期结束，完成发送工单消息取消人工回访{}", doctorAssistantMqMsg);
        }
    }

    @SneakyThrows
    @Override
    public void returnVisit(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("topic:topId_doctor_assistant_work_order,tag : tagId_patient_visit_delay consultMqMsg:{}", doctorAssistantMqMsg);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date endDate = sdf.parse(doctorAssistantMqMsg.getAlternateField());
        Date dateNow = new Date();
        if ((dateNow.compareTo(endDate)) < 0) {
            //如果当前延时消费时间比周期时间小，则重新发送延时消息，否则，发送生成工单请求
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_patient_visit_delay",
                    MqDelayLevelEnum._24_HOUR.getDelayLevel(), doctorAssistantMqMsg);
            log.info("判断是否为用药周期中期，{}", doctorAssistantMqMsg);
        } else {
            //添加处方的医生和患者id
            mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate",
                    0, doctorAssistantMqMsg);
            log.info("用药周期中期，完成提醒健管进行人工回访{}", doctorAssistantMqMsg);
        }
    }

    @Override
    public void scaleConfirm(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("topic:topId_doctor_assistant_work_order,tag : tagId_scale_to_completed consultMqMsg:{}", doctorAssistantMqMsg);
        //根据随访id查询状态是否已填
        if (doctorAssistantMqMsg.getBusinessId().contains("&")) {
            Set<Long> survery = new HashSet<>();
            survery.add(Long.valueOf(doctorAssistantMqMsg.getBusinessId().substring(doctorAssistantMqMsg.getBusinessId().indexOf("&") + 1)));
            List<SurveySend> surveySend = surveySendDao.findByIds(survery);
            if (surveySend == null || surveySend.size() <= 0) {
                log.error("未查到随访信息{}", doctorAssistantMqMsg.getBusinessId());
                return;
            }
            if(!Objects.equals(surveySend.get(0).getActivityFlag(), SurveySend.ACTITITY_TYPE_Y)){
                return;
            }
            if (SurveySend.STATUS_ANSWERED > surveySend.get(0).getStatus() && surveySend.get(0).getAdPlanId() != 0l) {
                doctorAssistantMqMsg.setBusinessId(doctorAssistantMqMsg.getAlternateField() + doctorAssistantMqMsg.getBusinessId());
                //添加处方的医生和患者id
                mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate",
                        0, doctorAssistantMqMsg);
                log.info("处方患者24h未提交随访量表，待提醒患者{}", doctorAssistantMqMsg);

            }
        } else if (doctorAssistantMqMsg.getBusinessId().contains("*")) {//检查单
            ResponseVO<Boolean> responseVO = emrFeignClient.getCheckInfo(Long.valueOf(doctorAssistantMqMsg.getBusinessId().substring(doctorAssistantMqMsg.getBusinessId().indexOf("*") + 1)));
            if (responseVO.getCode() == 0) {
                List<Boolean> res = responseVO.getData();
                if (res.get(0)) {
                    doctorAssistantMqMsg.setBusinessId(doctorAssistantMqMsg.getAlternateField() + doctorAssistantMqMsg.getBusinessId());
                    //添加处方的医生和患者id
                    mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate",
                            0, doctorAssistantMqMsg);
                    log.info("处方患者24h未提交随访量表，待提醒患者{}", doctorAssistantMqMsg);

                }
            }
        }
    }

    @Override
    public void expiredExitGroup(ExpiredExitGroupMqMsg expiredExitGroupMqMsg) {
        // 再次确认是否需要退出组  查询cms
        if (expiredExitGroupMqMsg.getActivityTemplateId() == null || expiredExitGroupMqMsg.getGroupStatus() == null) {
            log.error("参数异常, 直接结束");
            return;
        }
        Boolean result = cmsFeignClient.expiredExitGroupCheck(expiredExitGroupMqMsg.getActivityTemplateId());
        if (!result) {
            log.info("校验结果不需要退组, activityTemplateId={}", expiredExitGroupMqMsg.getActivityTemplateId());
            return;
        }
        // 退出组
        BatchExitGroupRequest batchExitGroupRequest = new BatchExitGroupRequest();
        batchExitGroupRequest.setActivityTemplateId(expiredExitGroupMqMsg.getActivityTemplateId());
        batchExitGroupRequest.setOperType(OperateTypeEnum.CMS.getCode());
        batchExitGroupRequest.setOperUcUserId(expiredExitGroupMqMsg.getOperUcUserId());
        batchExitGroupRequest.setGroupStatus(expiredExitGroupMqMsg.getGroupStatus());
        activityGroupPatientDetailService.batchExitGroupAndGenerateRemindByGroupId(batchExitGroupRequest);
    }

    @Override
    public void doctorTeamRead(CommonMqMsg mqMsg) {
        patientCaseInfoService.updateReadStatus(mqMsg.getBusinessId(), null);
    }
}
