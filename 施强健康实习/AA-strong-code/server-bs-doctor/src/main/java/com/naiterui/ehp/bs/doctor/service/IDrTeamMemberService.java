package com.naiterui.ehp.bs.doctor.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.naiterui.ehp.bp.domain.DrTeamMember;

import java.util.List;

/**
 * 医生团队成员
 *
 * @author xushaohua
 * @date 2021-11-9 13:14:13
 */
public interface IDrTeamMemberService extends IService<DrTeamMember> {

    List<DoctorTeamMemberResponse> listTeamMemberByTeamId(Long teamId);
}