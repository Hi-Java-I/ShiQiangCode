package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.cure.entity.TreatmentServiceFeeSettingLog;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 诊疗服务费设置记录表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-20
 */
public interface TreatmentServiceFeeSettingLogService extends IService<TreatmentServiceFeeSettingLog> {

    List<TreatmentServiceFeeSettingLogResponse> queryTreatmentServiceFeeSettingLogs(TreatmentServiceFeeSettingLogRequest request);

    @Transactional(rollbackFor = Exception.class)
    TreatmentServiceFeeSettingLogResponse selectByCureId(TreatmentServiceFeeSettingLogRequest request);

    @Transactional(rollbackFor = Exception.class)
    Pair<Integer, Long> getFeeStatus(Long consultId);

    void batchInsert(List<TreatmentServiceFeeSettingLogAddRequest> requestList);

    void insert(TreatmentServiceFeeSettingLogAddRequest request);

    @Deprecated
    Map<Long, TreatmentServiceFeeSettingLogResponse> getByRecommendIds(List<Long> recommendIds);

    List<TreatmentServiceFeeSettingLogResponse> getByRecommendIdAndRecomType(List<TreatmentServiceFeeSettingLogRequest> request);

    List<TreatmentServiceFeeSettingLogResponse> getByParentSnList(List<String> parentSnList);
}
