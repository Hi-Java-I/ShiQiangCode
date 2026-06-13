package com.naiterui.ehp.bs.doctor.dao.cooperation.hospital;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lsx
 * @date 2023/03/19 14:48
 */
@Mapper
public interface CooperationHospitalConfigDao extends BaseMapper<CooperationHospitalConfigDO> {
    List<Long> getCooperationHospitalConfigByDoctorId(@Param("doctorId") Long doctorId);
}
