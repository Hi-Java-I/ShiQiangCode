package com.drstrong.health.user.mapper;

import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import org.mapstruct.Mapper;

@Mapper
public interface DoctorMapper extends BeanMapper<DoctorEntity, DoctorVO>{
}
