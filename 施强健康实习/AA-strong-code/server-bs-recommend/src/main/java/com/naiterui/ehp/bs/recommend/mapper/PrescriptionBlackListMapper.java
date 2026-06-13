package com.naiterui.ehp.bs.recommend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PrescriptionBlackListMapper {

    int getBlackListByDoctorId(@Param("doctorId") Long doctorId);
}
