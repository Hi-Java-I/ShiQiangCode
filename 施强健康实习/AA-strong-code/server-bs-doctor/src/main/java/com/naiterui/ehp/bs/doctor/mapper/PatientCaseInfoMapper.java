package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.PatientCaseInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:49
 */
@Mapper
public interface PatientCaseInfoMapper extends BaseMapper<PatientCaseInfo> {
    PatientCaseInfo selectBySessionId( @Param("sessionId")Long sessionId);
}