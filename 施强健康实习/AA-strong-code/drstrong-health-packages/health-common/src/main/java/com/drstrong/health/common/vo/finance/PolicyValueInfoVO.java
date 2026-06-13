package com.drstrong.health.common.vo.finance;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @Author zhangzhenwu
 * @Create 2025/01/10 16:45
 */
@Data
@ApiModel(value = "政策信息")
public class PolicyValueInfoVO {

    /**
     * 模式：1-固定金额  2-固定比例 3-无收益 4-总提成模式 5-医生汇总提成模式
     */
    private Integer policyMode;

    /**
     * minSales
     */
    private String minSales;

    /**
     * minSales
     */
    private String maxSales;

    /**
     * 政策值
     */
    private BigDecimal value;
}
