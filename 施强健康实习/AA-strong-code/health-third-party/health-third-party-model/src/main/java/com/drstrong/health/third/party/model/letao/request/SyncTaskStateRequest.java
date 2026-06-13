package com.drstrong.health.third.party.model.letao.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/5/10 17:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("同步待办状态的入参")
public class SyncTaskStateRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("中台待办id")
    @NotBlank(message = "中台待办id不能为空")
    private String taskId;
    @ApiModelProperty("变更前的状态,参照 cn.strong.letao.work.order.constants.WorkOrderState")
    private Long beforeState;
    @ApiModelProperty("变更后的状态,参照 cn.strong.letao.work.order.constants.WorkOrderState")
    @NotNull(message = "变更后的状态不能为空")
    private Long afterState;

    @ApiModelProperty("健康待办id，本次心身课堂对接暂时不需要使用")
    private String healthTodoId;
}
