package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.naiterui.ehp.bs.patient.domain.BackLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @description BackLogEntityMapper
 * @since 2025/8/1
 */
@Mapper
public interface BackLogEntityMapper extends BaseMapper<BackLogEntity> {

    List<PatientBacklogVO> queryBacklogList(@Param("queryPatientBacklogReq") QueryPatientBacklogReq queryPatientBacklogReq);

    IPage<PatientBacklogVO> pageQueryBacklog(Page<PatientBacklogVO> page, @Param("queryPatientBacklogReq") QueryPatientBacklogReq queryPatientBacklogReq);

}
