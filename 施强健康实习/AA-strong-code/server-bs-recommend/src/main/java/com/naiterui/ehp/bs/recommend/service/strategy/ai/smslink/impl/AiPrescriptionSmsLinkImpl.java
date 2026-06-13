package com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bo.ai.AiSmsLinkBuildBO;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.IAiSmsLinkStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName AiPrescriptionSmsLinkImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/21 18:03
 */
@Slf4j
@Component("prescription_issuance_smsLink")
public class AiPrescriptionSmsLinkImpl implements IAiSmsLinkStrategy {
    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    @Override
    public String buildSmsLink(AiSmsLinkBuildBO bo) {
        Long ucPatientId = bo.getUcPatientId();
        Long ucDoctorId = bo.getUcDoctorId();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("患者账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("医生账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }


        //查询医患待购处方父编号
        List<String> parentSn = instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(ucPatientId, ucDoctorId);
        if (CollUtil.isEmpty(parentSn)) {
            log.error("医患不存在未购处方,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            return StrUtil.EMPTY;
        }
        // 手机号:模板ID:参数1医生医院:参数2医生姓名:参数3链接
        String link = String.format(aiAgentProperties.getPatientPrescriptionWaitBuyLink(), patientVO.getPhone(), SmsConstant.NOTICE_PATIENT_VIEW_PRESCRIPTION_SMS,
                doctorVO.getHospitalName(), doctorVO.getName(), UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK_AI.getValue(),
                parentSn.size() > 1 ? 3 : 2, doctorVO.getUcUserId());
        if (parentSn.size() == 1) {
            link += "&prescriptionSn=" + parentSn.get(0);
        }
        return link;
    }
}
