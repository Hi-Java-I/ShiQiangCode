package com.drstrong.health.cure.service;

import com.drstrong.health.cure.request.ReserveActionRecordRequest;
import com.drstrong.health.cure.response.EffectiveScanSelectRecordResponse;

import java.time.LocalDateTime;

/**
 * <p>
 * 复诊行为记录表 服务类
 * </p>
 *
 * @author liping
 * @since 2024-04-24
 */
public interface IReserveActionRecordService {

    EffectiveScanSelectRecordResponse getEffectiveScanSelectRecord(ReserveActionRecordRequest request);

    EffectiveScanSelectRecordResponse getWriteOffReserveRecord(ReserveActionRecordRequest request);

}
