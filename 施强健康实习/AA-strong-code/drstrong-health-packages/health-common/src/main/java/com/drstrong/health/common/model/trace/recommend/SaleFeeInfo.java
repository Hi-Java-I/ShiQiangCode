package com.drstrong.health.common.model.trace.recommend;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author andy
 * @CDate 2025/1/16
 */
@Data
public class SaleFeeInfo {

    /**
     * 新药费
     */
    private BigDecimal medicineFee;
    /**
     * 政策费用
     */
    private BigDecimal policyFee;
    /**
     * 服务取整费用
     */
    private BigDecimal serviceRoundOffFee;
    /**
     * 医生自设费用
     */
    private BigDecimal doctorSelfSetFee;
    /**
     * 产权费
     */
    private BigDecimal propertyFee;
    /**
     * 结算政策
     */
    private List<String> policyInfoOwnerIds;
    /**
     * 结算政策指标
     */
    private String calculationDimensions;
    /**
     * 产权收益人ID
     */
    private Long propertyOwnerId;
    /**
     * 销售受益人ID
     */
    private Long ucDoctorId;
    /**
     * 医院ID
     */
    private Long hospitalId;
    /**
     * 科室ID
     */
    private Long departmentId;
    /**
     * 医生团队ID
     */
    private Long doctorTeamId;
}