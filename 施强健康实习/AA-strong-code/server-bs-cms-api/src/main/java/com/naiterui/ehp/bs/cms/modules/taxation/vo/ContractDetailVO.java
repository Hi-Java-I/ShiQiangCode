package com.naiterui.ehp.bs.cms.modules.taxation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/14
 */
@Data
@ApiModel(value = "ContractDetailVO", description = "合同详情响应体")
public class ContractDetailVO {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "合同状态")
    private String contractStatusStr;

    @ApiModelProperty(value = "合同号")
    private String contractNo;

    @ApiModelProperty(value = "用户账号")
    private Long userId;

    @ApiModelProperty(value = "甲方")
    private String firstParty;

    @ApiModelProperty(value = "乙方")
    private String secondParty;

    @ApiModelProperty(value = "合同名称")
    private String contractName;

    @ApiModelProperty(value = "合同有效期")
    private String durationOfContract;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "签署时间")
    private Date signedTime;

    @ApiModelProperty(value = "合同地址")
    private String contractUrl;

}
