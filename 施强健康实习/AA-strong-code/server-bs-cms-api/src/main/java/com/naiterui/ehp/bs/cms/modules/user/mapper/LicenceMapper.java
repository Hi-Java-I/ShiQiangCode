package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.Licence;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface LicenceMapper extends BaseMapper<Licence> {
    @Transactional(readOnly = true)
    List<Licence> getByDoctorId(@Param("doctorId") Long doctorId);

    List<Licence> getLicenceByIds(@Param("doctorIds") List<Long> doctorIds);
}
