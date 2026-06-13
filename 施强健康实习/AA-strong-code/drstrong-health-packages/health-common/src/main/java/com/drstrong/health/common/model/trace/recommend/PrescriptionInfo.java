package com.drstrong.health.common.model.trace.recommend;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/8/27
 */
@Data
public class PrescriptionInfo {

    /**
     * 业务关联ID/CODE/SN
     */
    private String correlationId;

    /**
     * sku code
     */
    private String skuCode;

    /**
     * 处方业务ID
     */
    private String businessId;

    /**
     * 来源编码(协定方编码/推荐处方编码/sku编码)
     */
    private String sourceCode;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 购买数量(协定方/推荐处方/活动套餐/单药品(套餐存在小数情况)
     */
    private BigDecimal quantity;

    /**
     * 政策配置表id
     */
    private Long policyId;

    /**
     * 政策类型 1-固定奖励(单位:元),2-比例提成,3-无收益
     */
    private Long policyType;

    /**
     * 政策金额/政策比例
     */
    private BigDecimal policyValue;

    /**
     * 指标维度
     */
    private String calculateType;

    private String userId;

    private Integer userRoleType;

    private Date eventTime;

    private Integer onlyPrescription = 1;

    /**
     * 新收入模式参数
     */

    private String saleFeeInfo;
    private String returnSaleFeeInfo;
    private String amountRelationKeys;
    private String doctorPolicyValue;


    public String getUniqueKey(){
        return skuCode + StrUtil.UNDERLINE + businessId + StrUtil.UNDERLINE + sourceCode + StrUtil.UNDERLINE + userId + StrUtil.UNDERLINE + userRoleType + StrUtil.UNDERLINE + policyId;
    }
}
