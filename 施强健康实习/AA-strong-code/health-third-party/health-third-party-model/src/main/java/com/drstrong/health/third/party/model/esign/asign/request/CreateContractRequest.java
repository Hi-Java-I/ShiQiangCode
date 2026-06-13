package com.drstrong.health.third.party.model.esign.asign.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.LinkedHashMap;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@Data
@ApiModel(description = "爱签创建合同请求体")
public class CreateContractRequest implements Serializable {

    private static final long serialVersionUID = 6231248476170962988L;

    @ApiModelProperty("合同号")
    private String contractNo;

    @ApiModelProperty("合同编号")
    private String contractCode;

    @ApiModelProperty("合同名称")
    private String contractName;

    @ApiModelProperty("合同有效期天数")
    private Integer validityDays;

    @ApiModelProperty("合同模板填充数据")
    private LinkedHashMap<String, String> param;

    @ApiModelProperty("回调通知地址")
    private String callback;

    public static CreateContractRequest buildParamsForCreateContract(String contractCode, String contractName, String templateCode, Integer validityDays, LinkedHashMap<String, String> param, String callback) {
        CreateContractRequest createContractRequest = new CreateContractRequest();
        createContractRequest.setContractNo(contractCode);
        createContractRequest.setContractName(contractName);
        createContractRequest.setContractCode(templateCode);
        createContractRequest.setValidityDays(validityDays);
        createContractRequest.setParam(param);
        createContractRequest.setCallback(callback);
        return createContractRequest;
    }

    /**
     * 委托签署协议,模板参数构建
     */
    public static LinkedHashMap<String, String> isEntrustToSignTheAgreement(String name, String idNo) {
        LinkedHashMap<String, String> param = new LinkedHashMap<>(5);
        param.put("姓名", name);
        param.put("身份证号", idNo);
        return param;

    }

}
