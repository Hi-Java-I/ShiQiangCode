package com.drstrong.health.third.party.model.letao.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/16 16:51
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("提交合作周期变更申请的 响应值")
public class SubmitChangeApprovalResponse implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("oa对应的机构id")
    private Integer oaOrgId;

    @ApiModelProperty("表单申请记录id（唯一）")
    private String workflowId;
}
