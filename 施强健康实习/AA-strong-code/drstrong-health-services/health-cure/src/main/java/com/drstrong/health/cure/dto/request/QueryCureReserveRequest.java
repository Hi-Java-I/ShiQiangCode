package com.drstrong.health.cure.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/6/30
 */
@Data
@ApiModel(value = "QueryCureReserveRequest", description = "预约记录搜索参数")
public class QueryCureReserveRequest {

    @ApiModelProperty(value = "当前页面", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "医生id", required = true)
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id", required = true)
    private Long ucDoctorId;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "搜索姓名")
    private String searchName;

    /**
     *  就诊人搜索字段
     */
    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;


    @ApiModelProperty(value = "查询时间，格式yyyy-MM")
    private String searchDate;

    @ApiModelProperty(value = "查询开始时间", hidden = true)
    private String searchDateStart;

    @ApiModelProperty(value = "查询结束时间", hidden = true)
    private String searchDateEnd;

    @ApiModelProperty(value = "预约状态集合 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private List<Integer> reserveStateList;
}
