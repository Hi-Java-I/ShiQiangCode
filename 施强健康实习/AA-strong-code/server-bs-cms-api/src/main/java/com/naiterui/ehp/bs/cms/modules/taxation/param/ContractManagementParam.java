package com.naiterui.ehp.bs.cms.modules.taxation.param;

import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/7
 */
@Data
@ApiModel(value = "ContractManagementParam", description = "合同列表请求体")
public class ContractManagementParam extends PageParamsVO {

    @ApiModelProperty(value = "用户账号")
    private Long userId;

    @ApiModelProperty(value = "乙方")
    private String secondParty;

    @ApiModelProperty(value = "集团ID（0：集团性质，1：海南互联网医院，2：桐庐互联网医院）")
    private Integer agencyId;

    @ApiModelProperty(value = "合同编号")
    private String contractCode;

    @ApiModelProperty(value = "合同状态（0：待签名，1：签署成功，2：签署失败， 3：已过期）")
    private Integer contractStatus;

    @ApiModelProperty(value = "合同创建开始时间")
    private Date createTimeFrom;

    @ApiModelProperty(value = "合同创建结束时间")
    private Date createTimeTo;

}
