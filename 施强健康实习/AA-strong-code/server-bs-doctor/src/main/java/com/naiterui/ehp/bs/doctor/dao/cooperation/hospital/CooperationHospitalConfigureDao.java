package com.naiterui.ehp.bs.doctor.dao.cooperation.hospital;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.CooperationInfoDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/15 14:45
 */
@Mapper
public interface CooperationHospitalConfigureDao extends BaseMapper<CooperationHospitalConfigureDO> {
    List<CooperationInfoDTO> getCooperationInfoByDoctorId(@Param("doctorId") Long doctorId);

    CooperationHospitalDoctorInfoDO getCooperationHospitalDoctorInfoInfoByDoctorId(@Param("doctorId") Long doctorId);
}
