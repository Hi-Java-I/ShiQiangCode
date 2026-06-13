package com.drstrong.health.third.party.model.oa;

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
 * @date 2025/10/20 14:32
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("更新审批流的请求入参")
public class UpdateApprovalStatusRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务类型,见 com.drstrong.health.third.party.enums.oa.OaWorkFlowBusinessTypeEnum")
    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    @ApiModelProperty("业务ID")
    @NotBlank(message = "业务ID不能为空")
    private String workflowId;

    @ApiModelProperty("审批结果,见 com.drstrong.health.third.party.enums.oa.OaWorkFlowApproveStatusEnum")
    @NotNull(message = "审批结果不能为空")
    private Integer approveResultStatus;
}
