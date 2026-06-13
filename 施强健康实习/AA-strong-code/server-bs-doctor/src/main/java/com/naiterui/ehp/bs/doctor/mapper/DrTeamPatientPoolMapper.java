package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrTeamPatientPool;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface DrTeamPatientPoolMapper extends BaseMapper<DrTeamPatientPool> {

    /**
     * 患者加入的医生团队简要信息
     * @param ucPatientId
     * @return
     */
    List<DrTeamVO> patientJoinDoctorTeamList(@Param("ucPatientId") Long ucPatientId);


    /**
     * 患者加入团队数量
     * @param ucPatientId
     * @return
     */
    Integer getJoinDrTeamCountByUcPatientId(@Param("ucPatientId") Long ucPatientId);
}
