package com.naiterui.ehp.bs.cms.modules.taxation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/7
 */
@Data
@ApiModel(value = "ContractManagementVO", description = "合同管理响应体")
public class ContractManagementVO {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "合同号")
    private String contractNo;

    @ApiModelProperty(value = "合同名称")
    private String contractName;

    @ApiModelProperty(value = "用户账号")
    private Long userId;

    @ApiModelProperty(value = "乙方")
    private String secondParty;

    @ApiModelProperty(value = "甲方")
    private String firstParty;

    @ApiModelProperty(value = "合同状态")
    private String contractStatusStr;

    @ApiModelProperty(value = "合同有效期")
    private String durationOfContract;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
