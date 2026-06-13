package com.drstrong.health.third.party.model.esign.asign.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@Data
@ApiModel(description = "爱签发起预签署请求体")
public class AddSignerRequest implements Serializable {

    private static final long serialVersionUID = -4904120452424407750L;

    @ApiModelProperty("合同ID")
    private String contractNo;

    @ApiModelProperty("印章编号")
    private String sealNo;

    @ApiModelProperty("唯一识别码（对应签章唯一标识码，idNo）")
    private String account;

    @ApiModelProperty("模板设定关键字")
    private String signKey;

    @ApiModelProperty("是否包含公司")
    private Integer includeCompany;

    @ApiModelProperty("签名类型")
    private Integer signType;

    public static AddSignerRequest buildParamsForAddSignerRequest(String contractNo, String account, String sealNo, String signKey, Integer includeCompany, Integer signType) {
        AddSignerRequest addSignerRequest = new AddSignerRequest();
        addSignerRequest.setContractNo(contractNo);
        addSignerRequest.setSealNo(sealNo);
        addSignerRequest.setAccount(account);
        addSignerRequest.setSignKey(signKey);
        addSignerRequest.setIncludeCompany(includeCompany);
        addSignerRequest.setSignType(signType);
        return addSignerRequest;
    }
}
