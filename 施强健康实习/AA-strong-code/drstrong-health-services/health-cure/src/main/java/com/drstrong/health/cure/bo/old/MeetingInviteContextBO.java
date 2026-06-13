package com.drstrong.health.cure.bo.old;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.handler.AvatarUrlResolver;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class MeetingInviteContextBO {

    @Resource
    private AvatarUrlResolver avatarUrlResolver;

    public MeetingInviteUserBO buildFromDoctor(DoctorVO doctor) {
        return new MeetingInviteUserBO(
                doctor.getUcUserId(),
                UserTypeEnum.DOCTOR,
                UserUtil.getEmUserId(doctor.getUcUserId(), UserTypeEnum.DOCTOR),
                doctor.getName(),
                avatarUrlResolver.resolve(UserTypeEnum.DOCTOR.getValue(), doctor.getHeadUrl())
        );
    }

    public MeetingInviteUserBO buildFromPatient(PatientVO patient) {
        return new MeetingInviteUserBO(
                patient.getUcUserId(),
                UserTypeEnum.PATIENT,
                UserUtil.getEmUserId(patient.getUcUserId(), UserTypeEnum.PATIENT),
                StrUtil.blankToDefault(patient.getName(), patient.getNickName()),
                avatarUrlResolver.resolve(UserTypeEnum.PATIENT.getValue(), patient.getHeadUrl())
        );
    }
}
