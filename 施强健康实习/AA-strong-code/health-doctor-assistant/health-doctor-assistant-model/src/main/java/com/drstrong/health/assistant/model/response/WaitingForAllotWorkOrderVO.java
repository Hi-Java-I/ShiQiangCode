package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("待处理工单")
public class WaitingForAllotWorkOrderVO extends ListWorkOrderVO implements Serializable {

    @ApiModelProperty("完成标签")
    private Integer stateTag;

    @ApiModelProperty("转交标签展示标识：0-不展示，1-展示")
    private Integer transferFlag;

    @ApiModelProperty("患者回复标签展示标识：0-不展示，1-展示")
    private Integer patientReplyFlag;

    @ApiModelProperty("关联标签展示标识：0-不展示，1-展示")
    private Integer relationFlag;

    @ApiModelProperty("分配次数标签展示标识：0-不展示，1-展示")
    private Integer allotTimeFlag;

}
