package com.naiterui.ehp.bs.cms.modules.oms.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/7/8
 */
@Data
@ApiModel
public class CureConsultHistoryDTO {

    @ApiModelProperty("问诊id")
    private String cureConsultId;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊")
    private Integer consultStatus;

    @ApiModelProperty("创建时间")
    private Date createdAt;

}
