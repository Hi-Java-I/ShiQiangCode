package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@ApiModel("团队数据所有指标明细")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TeamIndicatorsDetailResponse {

    @ApiModelProperty("自增主键")
    private Long id;

    @ApiModelProperty("团队ID")
    private Long teamId;

    @ApiModelProperty("团队名称")
    private String teamName;

    @ApiModelProperty("团员ID")
    private Long memberId;

    @ApiModelProperty("团员UCID")
    private Long ucMemberId;

    @ApiModelProperty("团员姓名")
    private String memberName;

    @ApiModelProperty("团员身份(0团长 1成员 2管理员 3上级专家)")
    private Integer memberType;

    @ApiModelProperty("患者数")
    private BigDecimal patientCnt;

    @ApiModelProperty("问诊数")
    private BigDecimal interviewCnt;

    @ApiModelProperty("处方数")
    private BigDecimal recomCnt;

    @ApiModelProperty("问卷收集数")
    private BigDecimal scaleRecordCnt;

    @ApiModelProperty("复诊预约数")
    private BigDecimal reserveCnt;

    @ApiModelProperty("服务患者数")
    private BigDecimal servicePatientCnt;

    @ApiModelProperty("案例分享数")
    private BigDecimal shareCaseCnt;

    @ApiModelProperty("平均患者满意度")
    private BigDecimal patientSatisfaction;

    @ApiModelProperty("锦旗数")
    private BigDecimal pennantCnt;

    @ApiModelProperty("统计类型：1-日 2-周 3-月 4-累计")
    private Integer statType;

    @ApiModelProperty("统计日期:日 2021-07-21; 周 2021-07-19; 月 2021-07-01")
    private LocalDate statDate;

}
