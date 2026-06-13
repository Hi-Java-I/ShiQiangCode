package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.ConsultSession;
import com.naiterui.ehp.bs.cms.modules.user.vo.ConsultSessionVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface ConsultSessionMapper extends BaseMapper<ConsultSession> {
    @Transactional(readOnly = true)
    List<ConsultSessionVO> getByDoctorId(@Param("doctorId") Long doctorId);

    @Transactional(readOnly = true)
    List<ConsultSessionVO> getByPatient(@Param("patientId") Long patientId);

}
