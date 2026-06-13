package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/25
 */
@Data
@ApiModel("通话数据导出VO")
public class CdrExportVO {

    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("电话外呼数")
    private Integer callOut;

    @ApiModelProperty("成功接通数")
    private Integer successConnections;

    @ApiModelProperty("电话沟通的患者去重数")
    private Integer distinctPatientCount;

    @ApiModelProperty("大区")
    private String majorAreaName;

    @ApiModelProperty("分公司")
    private String branchOfficeName;

    @ApiModelProperty("宣广部门")
    private String dptName;

    @ApiModelProperty("岗位")
    private String jobName;
}
