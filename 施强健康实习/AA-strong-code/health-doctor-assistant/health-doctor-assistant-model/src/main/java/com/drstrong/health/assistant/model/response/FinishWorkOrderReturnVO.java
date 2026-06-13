package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title FinishWorkOrderReturnVO
 * @description
 * @create 2023/11/20
 */
@Data
public class FinishWorkOrderReturnVO extends OperateWorkOrderReturnVO {

    @ApiModelProperty("弹窗标识：1-弹处方判断 2-弹疗效跟踪 3-弹处方判断+疗效跟踪 4-待加入全病程工单 5-复诊提醒工单 7-需求跟踪结果（导致私聊、需求跟踪、患者私聊） 8-随访任务 9-电话问诊待确认")
    private Integer tipFlag;

}
