package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.WorkPoint;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 工单积分表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Mapper
public interface WorkPointMapper extends BaseMapper<WorkPoint> {
    List<DataAnalyseSumDTO> getDataAnalyseSumDTO(@Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);


    IPage<DataAnalyseWorkOrderPointsResp> pageWorkPoints(Page<?> page, @Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo);

    List<DataAnalyseWorkOrderPointsResp> listWorkPoints( @Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo);
}
