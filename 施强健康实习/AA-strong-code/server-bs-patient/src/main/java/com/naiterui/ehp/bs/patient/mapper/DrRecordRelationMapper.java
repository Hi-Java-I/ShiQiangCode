package com.naiterui.ehp.bs.patient.mapper;

import org.apache.ibatis.annotations.Param;
import org.mapstruct.Mapper;

@Mapper
public interface DrRecordRelationMapper {
    Integer selectAgencyIdByDoctorId(@Param("doctorId") Long doctorId);
}
