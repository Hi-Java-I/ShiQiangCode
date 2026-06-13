package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("患者待办MQ消息")
public class PatientBacklogMqMsg extends BaseMessage {

    @ApiModelProperty("待办ID")
    private Long backlogId;

    @ApiModelProperty("待办类型(PatientBacklogBusinessTypeEnum)")
    private Integer backlogType;

    @ApiModelProperty("待办操作类型(PatientBacklogOperationEnum)")
    private Integer backlogOperation;

    @ApiModelProperty("待办人ucId")
    private Long ucOwnerId;

    @ApiModelProperty("待办状态(PatientBackLogStatusEnum)")
    private Integer backlogStatus;

    @ApiModelProperty("待办标题")
    private String backlogTitle;

    @ApiModelProperty("待办内容")
    private String backlogContent;

    @ApiModelProperty("待办业务ID")
    private String businessId;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("操作人ucId")
    private Long operateUcId;
}
