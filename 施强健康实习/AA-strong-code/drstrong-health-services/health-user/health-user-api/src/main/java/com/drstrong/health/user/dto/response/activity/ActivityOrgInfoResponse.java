package com.drstrong.health.user.dto.response.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ActivityOrgInfoResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("机构名称")
    private String orgName;

    @ApiModelProperty("机构层级")
    private Integer orgLevel;

    @ApiModelProperty("关联项目id")
    private Long projectId;

    @ApiModelProperty("负责人")
    private String leaderName;

    @ApiModelProperty("计划任务数")
    private Integer planTaskCount;

    @ApiModelProperty("完成任务数")
    private Integer finishTaskCount;

    @ApiModelProperty("患者扫描二维码")
    private String patientQrcode;

    @ApiModelProperty("查询本机构完成任务数")
    private Integer queryFinishTaskCount;

    @ApiModelProperty("查询本机构及子机构完成任务数")
    private Integer queryAllFinishTaskCount;

    @ApiModelProperty("子机构信息")
    private List<ActivityOrgInfoResponse> childActivityOrgInfoList;

    public void setId(Long id) {
        this.id = id;
        this.orgId = id;
    }

    public void setOrgId(Long orgId) {
        this.id = orgId;
        this.orgId = orgId;
    }
}
