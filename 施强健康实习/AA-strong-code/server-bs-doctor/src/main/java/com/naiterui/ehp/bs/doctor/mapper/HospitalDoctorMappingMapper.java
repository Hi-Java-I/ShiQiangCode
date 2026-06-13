package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.HospitalDoctorMapping;
import com.naiterui.ehp.bs.doctor.dto.HospitalDoctorDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/9 9:52
 */
@Mapper
public interface HospitalDoctorMappingMapper extends BaseMapper<HospitalDoctorMapping> {

    List<HospitalDoctorMapping> listByDepIdAndDocId(@Param("query") HospitalDoctorDTO query);

}
