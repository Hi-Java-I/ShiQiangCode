package com.drstrong.health.cure.response;

import com.drstrong.health.finance.model.response.EffectiveScanQueryResponse;
import lombok.Data;

import java.util.List;

@Data
public class EffectiveScanSelectRecordResponse {

    /**
     * 复诊记录（核销复诊预约单用）
     */
    private List<ReserveActionRecordResponse> completeReserveActionRecordList;

    /**
     * 复诊记录（确认有效扫码用）
     */
    private List<ReserveActionRecordResponse> completeScanReserveActionRecordList;

    /**
     * 未生效/无效扫码记录
     */
    private List<EffectiveScanQueryResponse> effectiveScanQueryResponseList;

}
