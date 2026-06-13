package com.naiterui.ehp.bs.doctor.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;

import java.util.List;

/**
 * 医生团队
 *
 * @author zzw
 * @date 2021-08-23 14:35:48
 */

public interface IDrTeamPatientPoolService extends IService<DrTeamPatientPool> {

    /**
     * 患者是否医生团队
     *
     * @param ucPatientId
     * @return
     */
    boolean patientExistDoctorTeam(Long ucPatientId);


    /**
     * ucPatientId
     * @param ucPatientId
     * @return
     */
    List<DrTeamVO> patientJoinDoctorTeamList(Long ucPatientId);

    /**
     * 患者加入医生团队
     * @param ucPatientId
     * @param teamId
     * @return
     */
    boolean patientJoinDoctorTeam(Long ucPatientId, Long teamId);
}