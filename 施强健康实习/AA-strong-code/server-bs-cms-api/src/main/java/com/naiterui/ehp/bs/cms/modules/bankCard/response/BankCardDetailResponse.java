package com.naiterui.ehp.bs.cms.modules.bankCard.response;

import com.drstrong.health.common.sensitive.annotation.SensitiveIdCard;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.cms.modules.settlement.response.OperateLogResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 银行卡信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "医生银行卡信息")
@JsonInclude(JsonInclude.Include.ALWAYS)
public class BankCardDetailResponse extends BankCardResponse {

    private static final long serialVersionUID = 825252946129781485L;

    @ApiModelProperty("开户行")
    private String branch;

    @SensitiveIdCard
    @ApiModelProperty("证件号")
    private String idCard;

    @ApiModelProperty("关联合同")
    private List<UcContractDetailVO> affiliatedContracts;

    @ApiModelProperty("操作日志")
    private List<OperateLogResponse> operateLogs;
}