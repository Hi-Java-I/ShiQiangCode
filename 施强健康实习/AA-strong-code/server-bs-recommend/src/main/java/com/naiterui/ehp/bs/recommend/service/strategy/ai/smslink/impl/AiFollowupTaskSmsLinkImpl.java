package com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.impl;

/**
 * @ClassName AiFollowupTaskSmsLinkImpl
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
@Component("followupTrack_issuance_smsLink")
public class AiFollowupTaskSmsLinkImpl implements IAiSmsLinkStrategy {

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
        //您好！我是${1}医院${2}医生的线上助手。${3}是您的复诊日，如已复诊，请上传病历并填写下次复诊日期，以便更好的为您提供全病程服务；如未复诊，请进行线上预问诊。具体操作请点击：https://wx.drstrong.cn/link.html${4}
        Long ucPatientId = bo.getUcPatientId();
        Long ucDoctorId = bo.getUcDoctorId();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("复诊跟踪短信-患者账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("复诊跟踪短信-医生账号不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }

        List<CureReserveWorkOrderDTO> cureList = cureFeignPlus.getToConsultCureReservesByDoctorPatientAndDate(LocalDate.now().minusDays(1), ucDoctorId, ucPatientId);
        if(CollectionUtils.isEmpty(cureList)){
            log.error("复诊跟踪短信-复诊日不存在预约单,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }

        GroupBaseInfoVO patientPrivateGroup = imRemotePlus.getGroupBaseInfoByBusinessInfo(
                ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(patientPrivateGroup)||Objects.isNull(patientPrivateGroup.getGroupId())){
            log.error("复诊跟踪短信-患者私聊群不存在,ucPatientId:{}", ucPatientId);
            return StrUtil.EMPTY;
        }
        String groupId = patientPrivateGroup.getGroupId();
        Date reserveDate = cureList.get(0).getReserveDate();
        LocalDate localDate = reserveDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        String dateStr = localDate.format(DateTimeFormatter.ofPattern("M月d日"));
        String hospitalName = doctorVO.getHospitalName().replaceAll("医院$", "");
        return String.format(aiAgentProperties.getFollowupOrTaskSmsLink(), patientVO.getPhone(), SmsConstant.NOTICE_PATIENT_FOLLOWUP_TASK_SMS,
                hospitalName, doctorVO.getName(), dateStr, UcUserSourceEnum.FOLLOWUP_TASK_SMS_LINK_AI.getValue(),
                5, doctorVO.getUcUserId(), groupId, 2);
    }
}
