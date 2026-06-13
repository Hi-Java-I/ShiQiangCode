package com.naiterui.ehp.bs.patient.utils;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.mq.BaseMessage;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.patient.constants.MessageMqConstant;
import com.naiterui.ehp.bs.patient.service.IRocketMQService;
import com.naiterui.ehp.bs.patient.utils.message.MessageConstant;
import com.naiterui.ehp.bs.patient.utils.message.OfflineMessageConstant;
import com.naiterui.ehp.bs.patient.vo.dto.MedicationRecomDTO;
import com.naiterui.ehp.bs.patient.vo.dto.mq.MessageRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/29
 */
@Component
@Slf4j
public class MqSendUtil {

    @Autowired
    private IRocketMQService rocketMQService;

    @Value("${bs.patient.rocketmq.topic.message-subscribe-topic}")
    private String messageSubscribeTopic;

    @Value("${prescription.expire.hour:72}")
    private String prescriptionExpireHour;

    @Value("${new.income.version:false}")
    private Boolean newVersion;


    public void sendSubscribeMessage(Integer msgType, String openId, Doctor doctor, MedicationRecomDTO medicationRecomDTO) {
        //小程序跳转首页地址
        String index = ConfigKeyUtil.getString("wachat.miniprogram.path.indexPath");
        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setTopic(messageSubscribeTopic);
        messageRequest.setTag(MessageMqConstant.MESSAGE_SUBSCRIBE_TOPIC_TAG);
        BaseMessage mqMessage = new BaseMessage();
        switch (msgType) {
            case OfflineMessageConstant.CHINESE_RECOMMEND:
            case OfflineMessageConstant.WESTERN_RECOMMEND:
                //拼接处方跳转页参数
                String prescriptionPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.prescriptionDetailPath");
                String prescriptionPath = prescriptionPagePath + "&recommendId=" + medicationRecomDTO.getRecomId() + "&doctorId=" + doctor.getId();

                mqMessage.setContent(
                        "RECOM_INFO:" + doctor.getName() + ":" + medicationRecomDTO.getRecomType() + ":" + medicationRecomDTO.getPrice()
                                + ":医生为您开具了处方，点击查看详情:" + prescriptionPath + ":" + openId);
                break;
            case OfflineMessageConstant.HEALTH_RECOMMEND:
                //拼接健康辅助方跳转页参数
                String healthPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.healthDetailPath");
                String healthPath = healthPagePath + "&id=" + medicationRecomDTO.getRecomId() + "&doctorId=" + doctor.getId();
                mqMessage.setContent(
                        "RECOM_INFO:" + doctor.getName() + ":" + medicationRecomDTO.getRecomType() + ":" + medicationRecomDTO.getPrice()
                                + ":医生为您开具了处方，点击查看详情:" + healthPath + ":" + openId);
                //新收入新版本根据配置切换
                buildhealthRecommend(openId, doctor, medicationRecomDTO, mqMessage);
                break;
            case MessageConstant.TEMPLATEID_RECOM_EXPIRY_NOTICE:
                //拼接处方跳转页参数
                String casePagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");
                String casePath = casePagePath + "&prescriptionSn=" + medicationRecomDTO.getParentInstanceSn() + "&doctorId=" + doctor.getId();
                mqMessage.setContent(
                        "RECOM_EXPIRY_NOTICE:" + doctor.getName() + ":" + medicationRecomDTO.getRecomType() + ":" + medicationRecomDTO.getPrice()
                                + ":处方单有效时间为" + prescriptionExpireHour + "小时，请您及时购买:" + casePath + ":" + openId);
                //新收入根据配置切换版本
                buildTemplateidRecomExpiryNotice(openId, doctor, medicationRecomDTO, mqMessage, casePath);
                break;
            case OfflineMessageConstant.ILLNESS_CONSULTING:
            case OfflineMessageConstant.COMMON:
                if (doctor.getName() != null) {
                    //默认跳转首页
                    mqMessage.setContent(
                            "DOCTOR_ACCEPT_CONSULT:医生给您发送了一条消息，点击可查看并回复:" + doctor.getName() + ":" + index + ":" + openId);
                }else if (Objects.equals(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), doctor.getType())){
                    //医生助手消息
                    mqMessage.setContent(
                            "DOCTOR_ACCEPT_CONSULT:医生助手给您发送了一条消息:" + "医生助手" + ":" + index + ":" + openId);
                }
                break;
            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT:
                //默认跳转首页
                mqMessage.setContent(
                        "DOCTOR_ACCEPT_CONSULT:医生已接诊:" + doctor.getName() + ":" + index + ":" + openId);
                break;
            case MessageConstant.ORDER_NO_BUY:
                String orderNoBuyPath = ConfigKeyUtil.getString("wachat.miniprogram.path.orderPath");
                String caseNoBugAllPath = orderNoBuyPath + "&orderId=" + (StringUtils.isNotBlank(medicationRecomDTO.getOrderSn())?medicationRecomDTO.getOrderSn():medicationRecomDTO.getOrderId());
                //先默认不传医生姓名
                mqMessage.setContent(
                        "ORDER_NO_BUY:" + medicationRecomDTO.getPrice() + ":" + caseNoBugAllPath + ":" + openId);
                break;
            case MessageConstant.APPOINTMENT_CANCELLATION:
                //拼接预约单详情页面
                String reservePath = ConfigKeyUtil.getString("wachat.miniprogram.path.reservePath");
                reservePath = reservePath + "&reserveId=" + medicationRecomDTO.getReserveId();
                mqMessage.setContent(
                        "APPOINTMENT_CANCELLATION:" + medicationRecomDTO.getDoctorName() + ":" + medicationRecomDTO.getReserveDate() + ":" + reservePath + ":" + openId);
                break;
            case OfflineMessageConstant.PRESCRIPTION_INSTANCE:
                //拼接处方跳转页参数
                String prePagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");
                String prePath = prePagePath + "&prescriptionSn=" + medicationRecomDTO.getParentInstanceSn() + "&doctorId=" + doctor.getId();

                mqMessage.setContent(
                        "RECOM_INFO:" + doctor.getName() + ":" + medicationRecomDTO.getRecomType() + ":" + medicationRecomDTO.getPrice()
                                + ":医生为您开具了处方，点击查看详情:" + prePath + ":" + openId);
                break;
            default:
                break;
        }
        if (mqMessage.getContent() != null) {
            messageRequest.setMessage(mqMessage);
            log.info("====== 消息主体 : {}", messageRequest);
            rocketMQService.sendMessage(messageRequest);
        }
    }

    private void buildTemplateidRecomExpiryNotice(String openId, Doctor doctor, MedicationRecomDTO medicationRecomDTO, BaseMessage mqMessage, String casePath) {
        if (newVersion) {
            mqMessage.setContent(
                    "NEW_RECOM_EXPIRY_NOTICE:" + doctor.getName() + ":" + medicationRecomDTO.getNewPrice()
                            + ":处方单有效时间为" + prescriptionExpireHour + "小时，请您及时购买:" + casePath + ":" + openId);
        }
    }

    private void buildhealthRecommend(String openId, Doctor doctor, MedicationRecomDTO medicationRecomDTO, BaseMessage mqMessage) {
        if (newVersion) {
            String healthPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");
            String healthPath = healthPagePath + "&prescriptionSn=" + medicationRecomDTO.getParentInstanceSn() + "&doctorId=" + doctor.getId();;
            mqMessage.setContent(
                    "NEW_RECOM_EXPIRY_NOTICE:" + doctor.getName() + ":" + medicationRecomDTO.getNewPrice()
                            + ":医生为您开具了处方，点击查看详情:" + healthPath + ":" + openId);
        }
    }
}
