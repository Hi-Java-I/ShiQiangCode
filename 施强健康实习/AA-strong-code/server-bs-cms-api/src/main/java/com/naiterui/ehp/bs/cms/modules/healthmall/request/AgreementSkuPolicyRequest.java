package com.naiterui.ehp.bs.cms.modules.healthmall.request;

import com.drstrong.health.product.model.request.incentive.SaveAgreementSkuPolicyRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/5/15
 */
@Data
public class AgreementSkuPolicyRequest extends SaveAgreementSkuPolicyRequest {

    private static final long serialVersionUID = -8030477469807009101L;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;
}
