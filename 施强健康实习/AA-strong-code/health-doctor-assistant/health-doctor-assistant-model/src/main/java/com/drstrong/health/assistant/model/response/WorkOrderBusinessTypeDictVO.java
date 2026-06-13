package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @version 1.0
 * @title WorkOrderBusinessTypeDictVO
 * @description
 * @create 2024/7/8
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "WorkOrderBusinessTypeDictVO", description = "工单类型字典VO")
public class WorkOrderBusinessTypeDictVO {

    @ApiModelProperty("工单业务类型")
    private Integer eventType;

    @ApiModelProperty("工单业务类型描述")
    private String eventTypeContent;

}
