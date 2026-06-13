package com.drstrong.health.assistant.model.response;

import com.drstrong.health.imapi.domain.vo.WorkOrderGroupInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
@ApiModel("立即处理工单返回实体类")
public class HandleWorkOrderVO implements Serializable {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("事件规则id: EventIdConstant 实体类")
    private String eventId;

    @ApiModelProperty("是否是单聊回复事件")
    private boolean assistantPatientFlag;

    @ApiModelProperty("工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效")
    private Integer orderStatus;

    @ApiModelProperty("立即处理工单返回具体信息")
    private WorkOrderGroupInfoVO workOrderGroupInfo;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

}
