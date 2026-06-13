package com.naiterui.ehp.bs.doctor.vo.record;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/8
 */
@Data
@ApiModel(description = "审核工作量导出")
public class RecordExportCmsVO {

    @ApiModelProperty(value = "大区")
    private String region;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "修改内容")
    private String auditContent;

    @ApiModelProperty(value = "审核时间")
    private Date createdAt;

    @ApiModelProperty(value = "审核人")
    private String createdBy;

    @ApiModelProperty(value = "审核类型（ 1：认证 2：备案）")
    private String auditType;
}
