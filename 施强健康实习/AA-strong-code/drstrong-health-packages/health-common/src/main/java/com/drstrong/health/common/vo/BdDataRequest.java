package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "销售数据查询")
public class BdDataRequest {
    @ApiModelProperty("id类型 0-汇总数据 1-部门 2-BD 3-医生")
    private Integer idType;

    @ApiModelProperty("dept_id/bd_id/doctor_id")
    @JsonProperty(value = "hId")
    private Long hId;

    @ApiModelProperty("当前账号erpId")
    private String erpId;

    @ApiModelProperty("销售姓名")
    private String bdName;

    @ApiModelProperty(name = "dateType", value = "搜索时间类型 0-自选，1-今日，2-昨日，3-本周，4-上周，5-本月，6-上月，8-其他")
    private Integer dateType;

    @ApiModelProperty(name = "statType", value = "统计类型 0:自选 1:日 2:周 3:月")
    private Integer statType;

    @ApiModelProperty("开始日期")
    private String startDate;

    @ApiModelProperty("结束日期")
    private String endDate;



}
