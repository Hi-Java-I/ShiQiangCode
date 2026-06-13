package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.EffectiveWork;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 有效工单表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Mapper
public interface EffectiveWorkMapper extends BaseMapper<EffectiveWork> {

    List<DataAnalyseSumDTO> getDataAnalyseSumDTO(@Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);



    IPage<DataAnalyseWorkOrderPointsResp> pageEffectiveWork(Page<?> page, @Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo);


    List<DataAnalyseWorkOrderPointsResp> listEffectiveWork(@Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo);


    List<Long> findWorkIdByBusinessType(@Param("businessType") Integer businessType);
}
