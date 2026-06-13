package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgentStatusInquiryMsg extends BaseMessage{

    @NotNull(message = "ucUserId不能为空")
    private Long ucUserId;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    private Integer flag;

}
