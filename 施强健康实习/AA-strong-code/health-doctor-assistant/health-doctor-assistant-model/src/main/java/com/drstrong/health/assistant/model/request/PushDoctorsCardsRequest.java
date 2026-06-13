package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author xushaohua
 * @since 2022/12/12
 */
@Data
@ApiModel("推送医生名片请求实体类")
public class PushDoctorsCardsRequest {

    @ApiModelProperty(value = "医助用户中心Id 后端直接获取", hidden = true)
    private Long ucAssistantId;

    @ApiModelProperty(value = "医生id列表", required = true)
    @Size(min = 1, message = "医生数量不能小于1")
    @Size(max = 3, message = "医生数量不能大于3")
    private List<Long> doctorIds;

    @ApiModelProperty(value = "患者用户中心Id", required = true)
    @NotNull(message = "患者用户中心Id不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "群聊ID", required = true)
    @NotNull(message = "群聊ID不能为空")
    private String groupId;

}
