package com.drstrong.health.third.party.model.followup.request;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName HospitalFollowupWorkOrderRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 12:03
 */
@Data
public class HospitalFollowupStatusRequest implements Serializable {
    /**
     * 随访详情
     */
    private Long followupDetailId;

    /**
     *  随访状态
     */
    private List<Integer> detailStatusList;
}
