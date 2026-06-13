package com.drstrong.health.common.request.newfivedata;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhangzhenwu
 * @since 2024/04/22
 */
@Data
@ApiModel("数据组件查询request")
public class DataComponentRequest extends PageRequestDTO {

    @ApiModelProperty("1-今日，2-昨日，3-本周，4-上周，5-本月，6-上月")
    private Integer dateType;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("部门ID")
    private Long deptId;

    @ApiModelProperty("erpID")
    private String erpId;

    @ApiModelProperty("bd用户中心ID")
    private Long bdUcId;

    @ApiModelProperty("bd id")
    private Long bdId;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty(value = "部门列表", hidden = true)
    private List<Long> deptIds;

    @ApiModelProperty(value = "医生id列表", hidden = true)
    private List<Long> governDoctorIds;

    @ApiModelProperty(value = "当前erpId", hidden = true)
    private String currentErpId;

    @ApiModelProperty(value = "ck库名", hidden = true)
    private String dwFiveItemDataLibrary;

    @ApiModelProperty(value = "ehp库名", hidden = true)
    private String ehpLibrary;

    @ApiModelProperty(value = "绩效结算结果库名", hidden = true)
    private String performanceManagementLibrary;

    @ApiModelProperty(name = "statType", value = "统计类型 0:自选 1:日 2:周 3:月")
    private Integer statType;
}
