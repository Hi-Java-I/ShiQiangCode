package com.drstrong.health.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.AiComplaintPushMapper;
import com.drstrong.health.assistant.entity.AiComplaintPushEntity;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.service.AiComplaintPushService;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author chuangyin
 * @date 2025/12/23 11:25
 * @description
 */
@Service
@Slf4j
public class AiComplaintPushServiceImpl extends ServiceImpl<AiComplaintPushMapper, AiComplaintPushEntity> implements AiComplaintPushService {

    @Resource
    private SystemAlarmApi systemAlarmApi;
    @Resource
    private UcUserFacade ucUserFacade;
    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;


    /**
     * 通过工单和场景类型推送企微预警消息
     * @param workOrderId 工单ID
     * @param sceneType 场景类型：1-有坐班，2-无坐班
     * @param ucAssistantId 建管ID，有坐班时传值，无坐班时不用传
     */
    @Override
    public void pushAiComplaintByWorkOrderId(Long workOrderId, Integer sceneType, Long ucAssistantId) {

        if (workOrderId == null || sceneType == null) {
            log.error("pushAiComplaintByWorkOrderId 参数不能为空，workOrderId:{}, sceneType:{}", workOrderId, sceneType);
            return;
        }

        // 查询未推送的工单记录
        AiComplaintPushEntity aiComplaintPushEntity = this.lambdaQuery()
                .eq(AiComplaintPushEntity::getWorkOrderId, workOrderId)
                .ne(AiComplaintPushEntity::getPushStatus, 1)    // 已推送的不再重复推送
                .eq(AiComplaintPushEntity::getDelFlag, 0)
                .last("limit 1")
                .one();

        if (aiComplaintPushEntity == null) {
            log.info("pushAiComplaintByWorkOrderId 推送工单ID不存在，workOrderId:{}", workOrderId);
            return;
        }

        // 获取用户ID
        Long ucPatientId = aiComplaintPushEntity.getPatientUserId();
        Long ucDoctorId = aiComplaintPushEntity.getDoctorUserId();

        DoctorVO doctorVO = doctorFeignPlus.selectByUcDoctorId(ucDoctorId);
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        DaDoctorAssistantVO daDoctorAssistant = null;
        if (Objects.nonNull(ucAssistantId)){
            daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucAssistantId);
        }
        if(doctorVO == null || patientVO == null){
            log.error("查询用户信息失败，ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return;
        }
        BsUserInfoVO bsUserInfoVO = getBDInfo(ucDoctorId);

        // 构建推送请求
        ConstructionAlarmRequest constructionAlarmRequest = buildConstructionAlarmRequest(
                workOrderId, doctorVO, patientVO, daDoctorAssistant, bsUserInfoVO, ucPatientId, sceneType, ucAssistantId);
        // 推送
        String code = systemAlarmApi.sendPushSystemAlarm(constructionAlarmRequest).getCode();

        // 更新推送状态
        updatePushStatus(workOrderId, code);
    }

    // 查询BD信息
    private BsUserInfoVO getBDInfo(Long ucDoctorId) {
        BsUserInfoVO bsUserInfoVO = ucUserFacade.selectBDByDoctorId(ucDoctorId).getData();
        if (bsUserInfoVO == null) {
            log.warn("pushAiComplaintByWorkOrderId 查询医生绑定BD信息失败，ucDoctorId:{}", ucDoctorId);
        }
        return bsUserInfoVO;
    }

    // 更新推送状态
    private void updatePushStatus(Long workOrderId,String code) {
        if (StringUtils.equals(code, "0")) {
            this.lambdaUpdate()
                    .eq(AiComplaintPushEntity::getWorkOrderId, workOrderId)
                    .set(AiComplaintPushEntity::getPushStatus, 1)
                    .update(new AiComplaintPushEntity());
        } else {
            log.error("pushAiComplaintByWorkOrderId 推送企微预警消息失败，code:{}, workOrderId:{}", code, workOrderId);
            this.lambdaUpdate()
                    .eq(AiComplaintPushEntity::getWorkOrderId, workOrderId)
                    .set(AiComplaintPushEntity::getPushStatus, 2)
                    .update(new AiComplaintPushEntity());
        }
    }

    private static ConstructionAlarmRequest buildConstructionAlarmRequest(Long workOrderId, DoctorVO doctorVO, PatientVO patientVO, DaDoctorAssistantVO daDoctorAssistantVO,
                                                                          BsUserInfoVO bsUserInfoVO, Long ucPatientId, Integer sceneType, Long ucAssistantId) {
        // 原有实现保持不变
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        String doctorName = doctorVO.getName();
        String bdName = bsUserInfoVO != null ? bsUserInfoVO.getUserName() : null;

        StringBuilder content = new StringBuilder("投诉：AI识别患者-")
                .append(patientName).append("-")
                .append(ucPatientId).append("-")
                .append(patientVO.getPhone())
                .append(" (医生-")
                .append(doctorName).append("，");

        if (StringUtils.isNotBlank(bdName)) {
            content.append("BD-").append(bdName);
        } else {
            content.append("BD-无");
        }
        content.append(") 有投诉风险，已生成工单 (ID：");
        content.append(workOrderId).append(") 分配：");

        if (sceneType == 1) {
            // 场景1（有坐班）
            String assistantName = ucAssistantId != null && daDoctorAssistantVO != null && daDoctorAssistantVO.getRealName() != null
                    ? daDoctorAssistantVO.getRealName() : "未知";
            content.append("健管-")
                    .append(assistantName)
                    .append("，请立即处理。");
        } else if (sceneType == 2) {
            // 场景2（无坐班）
            content.append("暂无人工处理，请立即处理。");
        }

        ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
        constructionAlarmRequest.setMessageBody(content.toString());
        return constructionAlarmRequest;
    }


}
