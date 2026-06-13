package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  预约挂号统计
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CureReserveOrderStatisticsVO implements Serializable {

    private static final long serialVersionUID = -2347720561331820474L;

    @ApiModelProperty("医院/部门id/医生")
    private Long id;
    @ApiModelProperty("医院/部门名称/医生姓名")
    private String name;
    @ApiModelProperty("预约数")
    private Integer reserveCount = 0;
    @ApiModelProperty("取消预约数")
    private Integer cancelReserveCount = 0;
    @ApiModelProperty("预约取号数")
    private Integer takeNumCount = 0;
    @ApiModelProperty("预约退号数")
    private Integer returnNumCount = 0;
    @ApiModelProperty("过时作废数")
    private Integer abandonedCount = 0;
}
