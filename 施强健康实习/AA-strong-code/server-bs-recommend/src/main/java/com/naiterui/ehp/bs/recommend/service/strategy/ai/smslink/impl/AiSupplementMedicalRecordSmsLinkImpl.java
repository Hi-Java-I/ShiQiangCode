package com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bo.ai.AiSmsLinkBuildBO;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ImRemotePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.IAiSmsLinkStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;


@Slf4j
@Component("supplementRecord_issuance_smsLink")
public class AiSupplementMedicalRecordSmsLinkImpl implements IAiSmsLinkStrategy {

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    @Override
    public String buildSmsLink(AiSmsLinkBuildBO bo) {
        //您好！我是${1}医院${2}医生的线上助手，将为您提供全病程管理服务，请上传病历并填写下次复诊日期，点击：https://wx.drstrong.cn${3}
        Long ucPatientId = bo.getUcPatientId();
        Long ucDoctorId = bo.getUcDoctorId();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("补充诊疗记录-患者账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("补充诊疗记录-医生账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }

        GroupBaseInfoVO patientPrivateGroup = imRemotePlus.getGroupBaseInfoByBusinessInfo(
                ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(patientPrivateGroup) || Objects.isNull(patientPrivateGroup.getGroupId())) {
            log.error("补充诊疗记录-患者私聊群不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        String groupId = patientPrivateGroup.getGroupId();
        String hospitalName = doctorVO.getHospitalName().replaceAll("医院$", "");
        return String.format(aiAgentProperties.getSupplementSmsLink(),
                patientVO.getPhone(),
                SmsConstant.NOTICE_PATIENT_SUPPLEMENT_SMS,
                hospitalName,
                doctorVO.getName(),
                UcUserSourceEnum.SUPPLEMENT_SMS_LINK_AI.getValue(),
                5,
                doctorVO.getUcUserId(),
                groupId,
                2);
    }
}
