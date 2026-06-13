package com.naiterui.ehp.bs.cms.modules.oms.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 审核评价
 */
@Data
@ApiModel
@Valid
public class EvaluationUpdateDTO {

    @ApiModelProperty(value = "待审核的评价id集合")
    @NotEmpty
    private List<Long> evaluationIdList;

    @ApiModelProperty(value = "审核状态 0 待审核 1 审核 通过 2 审核不通过")
    private Integer auditStatus;
    public void setAuditStatus(Integer auditStatus){
        this.auditStatus = auditStatus;
        this.date = new Date();
    }

    @ApiModelProperty(value = "精选状态 0 默认  1 精选")
    private Integer chosenStatus;
    public void setChosenStatus(Integer chosenStatus){
        this.chosenStatus = chosenStatus;
        this.date = new Date();
    }

    @ApiModelProperty(value = "操作人名字")
    @NotNull(message = "操作人名字不得为空")
    private String operator;

    @ApiModelProperty(value = "操作人id")
    private Long operatorId;

    @ApiModelProperty(value = "修改时间")
    private Date date;

}
