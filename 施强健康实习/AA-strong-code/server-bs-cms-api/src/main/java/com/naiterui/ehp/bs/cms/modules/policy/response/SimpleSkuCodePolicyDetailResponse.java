package com.naiterui.ehp.bs.cms.modules.policy.response;

import com.drstrong.health.finance.model.bo.PolicyInfoBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Accessors(chain = true)
@Data
@ApiModel(value = "SimpleSkuCodePolicyDetailResponse")
public class SimpleSkuCodePolicyDetailResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "平台类型政策信息")
    private List<PolicyInfoBO> platformSkuTypePolicyInfo;

    @ApiModelProperty(value = "平台商品政策信息")
    private List<PolicyInfoBO> platformSkuCodePolicyInfo;

}
