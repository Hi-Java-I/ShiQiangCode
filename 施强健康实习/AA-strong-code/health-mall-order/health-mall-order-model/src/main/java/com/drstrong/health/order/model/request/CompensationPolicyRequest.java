package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @Author andy
 * @CDate 2024/11/26
 */
@Data
public class CompensationPolicyRequest {

    private List<String> orderSns;

    private List<String> parentOrderSns;

    private Integer orderType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

    /**
     * 触发结算  0 否  1 是
     */
    private Integer triggerSettlement = 0;

    /**
     * policyValueInfo有值时 是否覆盖重算: 0 否  1 是
     */
    private Integer overwrite = 0;

    /**
     * policy 是否更新: 0 否  1 是
     */
    private Integer policyUpdateFlag = 0;

    private boolean justRecommend = true;

}