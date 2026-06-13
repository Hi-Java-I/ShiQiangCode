package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.cure.entity.TreatmentServiceFeeSettingLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 诊疗服务费设置记录表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-20
 */
@Mapper
public interface TreatmentServiceFeeSettingLogMapper extends BaseMapper<TreatmentServiceFeeSettingLog> {

    List<TreatmentServiceFeeSettingLog> queryTreatmentServiceFeeSettingLogs(@Param("request") TreatmentServiceFeeSettingLogRequest request);

    void updateDeleteTreatmentServiceFeeSettingLogs(@Param("request") TreatmentServiceFeeSettingLogRequest request);


}
