package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataCompleteDTO {

    public final static Integer DAY= 1;
    public final static Integer WEEK= 2;
    public final static Integer MONTH= 3;
    public final static Integer ALL= 4;

    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    @ApiModelProperty("数据完善类型（1基本信息、2病史信息、3生活方式、4线下病历、5检查表单）")
    private Integer businessType;

    @ApiModelProperty("完善数量")
    private Long num;

    @ApiModelProperty("时间类型（1-日 2-周 3-月 4-累积）")
    private Integer statType;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天)")
    private LocalDate statDate;

}
