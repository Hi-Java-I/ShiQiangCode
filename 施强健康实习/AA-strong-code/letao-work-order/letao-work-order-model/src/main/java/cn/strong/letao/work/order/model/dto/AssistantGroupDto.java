package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 医助处理中(待处理,处理中)工单的群
 */
@Data
public class AssistantGroupDto {
    @ApiModelProperty("工单属于人id")
    private Long belongUserId;
    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;
    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;
}
