package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.response.cure.ReConsultWriteOffRecordResponse;
import com.drstrong.health.cure.entity.ReConsultationReservationWriteOffRecord;

import java.util.List;

/**
 * 复诊核销记录service
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:02 2024/9/5
 * @Description：复诊核销记录service
 * @Modified By：
 */
public interface IReConsultationReservationWriteOffRecordService extends IService<ReConsultationReservationWriteOffRecord> {
    List<ReConsultWriteOffRecordResponse> getReConsultWriteOffRecordByWorkOrderId(Long workOrderId);

}
