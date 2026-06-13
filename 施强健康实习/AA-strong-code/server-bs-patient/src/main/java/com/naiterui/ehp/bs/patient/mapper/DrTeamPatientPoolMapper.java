package com.naiterui.ehp.bs.patient.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamInfoVO;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;


@Mapper
public interface DrTeamPatientPoolMapper extends BaseMapper<DrTeamPatientPool> {


    /**
     * 患者加入的医生团队简要信息
     */
    Page<DrTeamVO> patientJoinDoctorTeamList(@Param("ucPatientId") Long ucPatientId, Page<DrTeamVO> page);


    DrTeamInfoVO getDoctorTeamInfoByTeamIdAndUcPatientId(@Param("teamId") Long teamId, @Param("ucPatientId") Long ucPatientId);

    List<Long> getDoctorTeamMemberUcId(@Param("teamId") Long teamId);
}
