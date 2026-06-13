package com.drstrong.health.user.dto.request.contract;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 17:48
 */
@Data
@ApiModel(description = "合同接收请求体")
public class ContractReceiveRequest implements Serializable {
    private static final long serialVersionUID = -5797739420262430448L;

    /**
     * 模板编号
     */
    @ApiModelProperty("模板编号")
    private String templateCode;

    /**
     * 合同编号
     */
    @ApiModelProperty("合同编号")
    private String contractNo;

    /**
     * 合同地址
     */
    @ApiModelProperty("合同地址")
    private String contractUrl;

    /**
     * 合同状态（0：待签名，1：签署中，2：签署成功，3：签署失败， 4：已过期）
     */
    @ApiModelProperty("合同状态（0：待签名，1：签署中，2：签署成功，3：签署失败， 4：已过期）")
    private Integer contractStatus;

    /**
     * 平台类型（0：施强，1：霖珑云）
     */
    @ApiModelProperty("平台类型（0：施强，1：霖珑云）")
    private Integer platformType;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("签署人身份证")
    private String idCard;


    /**
     * 乙方
     */
    @ApiModelProperty("乙方")
    private String secondParty;

    /**
     * 集团ID（0：集团性质，1：海南互联网医院，2：桐庐互联网医院）
     */
    @ApiModelProperty("集团ID（0：集团性质，1：海南互联网医院，2：桐庐互联网医院）")
    private Integer agencyId;

    /**
     * 甲方
     */
    @ApiModelProperty("甲方")
    private String firstParty;

    /**
     * 签署时间
     */
    @ApiModelProperty("签署时间")
    private LocalDateTime signedTime;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdTime;

    /**
     * 合同效力类型（0：永久有效，1：有效期限）
     */
    @ApiModelProperty("合同效力类型（0：永久有效，1：有效期限）")
    private Integer contractEffectType;

    /**
     * 合同生效时间
     */
    @ApiModelProperty("合同生效时间")
    private Date contractEffectTime;

    /**
     * 合同失效时间
     */
    @ApiModelProperty("合同失效时间")
    private Date contractLoseEffectTime;

    public static ContractReceiveRequest deepCopy(ContractReceiveRequest contractReceiveRequest) {
        ContractReceiveRequest result = new ContractReceiveRequest();
        result.setTemplateCode(contractReceiveRequest.getTemplateCode());
        result.setContractNo(contractReceiveRequest.getContractNo());
        result.setContractUrl(contractReceiveRequest.getContractUrl());
        result.setContractStatus(contractReceiveRequest.getContractStatus());
        result.setPlatformType(contractReceiveRequest.getPlatformType());
        result.setUserId(contractReceiveRequest.getUserId());
        result.setIdCard(contractReceiveRequest.getIdCard());
        result.setSecondParty(contractReceiveRequest.getSecondParty());
        result.setAgencyId(contractReceiveRequest.getAgencyId());
        result.setFirstParty(contractReceiveRequest.getFirstParty());
        result.setSignedTime(contractReceiveRequest.signedTime);
        result.setCreatedTime(contractReceiveRequest.getCreatedTime());
        result.setContractEffectType(contractReceiveRequest.getContractEffectType());
        result.setContractEffectTime(contractReceiveRequest.getContractEffectTime());
        result.setContractLoseEffectTime(contractReceiveRequest.contractLoseEffectTime);
        return result;
    }
}
