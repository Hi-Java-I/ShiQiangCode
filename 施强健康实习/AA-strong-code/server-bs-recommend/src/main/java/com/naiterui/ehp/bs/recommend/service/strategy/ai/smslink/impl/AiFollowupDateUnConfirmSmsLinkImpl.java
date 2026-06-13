package com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.impl;

/**
 * @ClassName AiFollowupDateUnConfirmSmsLinkImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/22 14:26
 */

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bo.ai.AiSmsLinkBuildBO;
import com.naiterui.ehp.bs.recommend.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ImRemotePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.IAiSmsLinkStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component("followupDateUnConfirm_issuance_smsLink")
public class AiFollowupDateUnConfirmSmsLinkImpl implements IAiSmsLinkStrategy {

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    @Override
    public String buildSmsLink(AiSmsLinkBuildBO bo) {
        //您好！我是${1}医院${2}医生的线上助手，请确认下次复诊日期，如已确认请 忽略。点击：https://wx.drstrong.cn/link.html${3}
        Long ucPatientId = bo.getUcPatientId();
        Long ucDoctorId = bo.getUcDoctorId();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("复诊日期-未确认短信-患者账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("复诊日期-未确认短信-医生账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }

        String hospitalName = doctorVO.getHospitalName().replaceAll("医院$", "");
        return String.format(aiAgentProperties.getFollowupDateUnConfirmSmsLink(), patientVO.getPhone(), SmsConstant.NOTICE_PATIENT_UN_CONFIRM_SMS,
                hospitalName, doctorVO.getName(), UcUserSourceEnum.FOLLOWUP_REMIND_SMS_LINK_AI.getValue(), 6, doctorVO.getUcUserId());
    }
}
