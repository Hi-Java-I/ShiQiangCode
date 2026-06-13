package com.drstrong.health.common.response.hospital.followup;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;


@Data
@Accessors(chain = true)
@ApiModel("患者随访阶段信息")
public class PatientFollowupPlanDetailInfoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("随访计划实例详情Id")
    private Long patientFollowupPlanDetailId;
    /**
     * 随访方式：1-虚拟电话 2-IM  逗号分隔
     */
    @ApiModelProperty("随访方式：1-虚拟电话 2-IM  逗号分隔")
    private String followupWay;

    @ApiModelProperty("随访方式描述")
    private String followWayDesc;

    /**
     * 随访结果
     */
    @ApiModelProperty("随访结果")
    private String followupResult;

    @ApiModelProperty("随访结果描述")
    private String followupResultDesc;
    /**
     * 转归结果
     */
    @ApiModelProperty("转归结果")
    private String transformation;

    @ApiModelProperty("转归结果描述")
    private String transformationDesc;
    /**
     * 投诉处理
     */
    @ApiModelProperty("投诉处理")
    private String complainDeal;

    @ApiModelProperty("投诉处理描述")
    private String complainDealDesc;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;
    /**
     * 阶段内容
     */
    @ApiModelProperty("阶段内容")
    private List<PhaseContentItemResponse> itemFillInfoList;
}
