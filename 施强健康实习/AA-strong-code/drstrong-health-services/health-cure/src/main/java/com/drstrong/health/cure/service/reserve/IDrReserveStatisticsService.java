package com.drstrong.health.cure.service.reserve;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.cure.dto.DrReserveStatisticsDTO;
import com.drstrong.health.cure.entity.DrReserveStatistics;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IDrReserveStatisticsService extends IService<DrReserveStatistics> {

    CommonResponse<ReserveStatisticsResponse> getLastDrReserveStatistics(Long ucDoctorId);

    PageResult<ReserveStatisticsResponse> getReserveStatisticsList(DrReserveStatisticsDTO dto);

    Boolean readReserveStatistics(DrReserveStatisticsDTO drReserveStatisticsDTO);

    Boolean readAllReserveStatistics(DrReserveStatisticsDTO drReserveStatisticsDTO);

    Map<Long, Boolean> batchCheckStatisticsExistForReserveDate(List<Long> ucDoctorIds, Date reserveDate);
}
