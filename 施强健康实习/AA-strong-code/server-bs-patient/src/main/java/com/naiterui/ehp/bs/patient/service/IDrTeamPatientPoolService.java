package com.naiterui.ehp.bs.patient.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamInfoVO;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamVO;

import java.util.List;
import java.util.Set;


/**
 * 医生团队
 *
 * @author zzw
 * @date 2023-06-28 14:35:48
 */

public interface IDrTeamPatientPoolService extends IService<DrTeamPatientPool> {


    PageVO<DrTeamVO> patientJoinDoctorTeamList(Long ucPatientId, PageParamVO paramVO);


    DrTeamInfoVO getDoctorTeamInfoByTeamIdAndUcPatientId(Long teamId, Long ucPatientId);

    List<Long> getDoctorTeamMemberUcId(Long teamId);
}