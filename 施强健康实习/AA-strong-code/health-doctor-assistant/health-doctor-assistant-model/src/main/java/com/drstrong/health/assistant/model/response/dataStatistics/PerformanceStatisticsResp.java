package com.drstrong.health.assistant.model.response.dataStatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: zsy
 * @Date: 2024/8/30 18:31
 */
@Data
public class PerformanceStatisticsResp implements Serializable {

    @ApiModelProperty("ERP ID")
    private String erp_id;

    @ApiModelProperty("用户ID")
    private String uc_user_id;

    @ApiModelProperty("真实姓名")
    private String real_name;

    @ApiModelProperty("岗位名称")
    private String job_name;

    @ApiModelProperty("工作时长")
    private BigDecimal working_hours;

    @ApiModelProperty("完成工单数")
    private BigDecimal complete_work_order_cnt;

    @ApiModelProperty("满意数")
    private BigDecimal satisfied_cnt;

    @ApiModelProperty("不满意数")
    private BigDecimal dissatisfied_cnt;

    @ApiModelProperty("回滚超三次工单数")
    private BigDecimal rollback_over_three_cnt;

    @ApiModelProperty("优秀案例数")
    private BigDecimal excellent_case_cnt;

    @ApiModelProperty("效益金额")
    private BigDecimal benifits;

    @ApiModelProperty("当月效益金额（已减去当月退款）")
    private BigDecimal totalBenefitSales;

    @ApiModelProperty("历史月退款金额")
    private BigDecimal totalRefundSales;

    @ApiModelProperty("总页数")
    private Integer cnt;
}
