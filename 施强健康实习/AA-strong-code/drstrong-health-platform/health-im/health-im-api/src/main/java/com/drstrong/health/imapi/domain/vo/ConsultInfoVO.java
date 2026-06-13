package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 问诊基本信息
 * @author xushaohua
 */
@Data
public class ConsultInfoVO {

    /**
     *  问诊id
     */
    @ApiModelProperty(value = "问诊id",required = false)
    private String consultId;

    /**
     * 问诊状态: -1无问诊 0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消
     */
    @ApiModelProperty(value = "问诊状态: -1无问诊 0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消",required = true)
    private String consultStatus;

    /**
     *  问诊类型
     */
    @ApiModelProperty(value = "问诊类型",required = false)
    private String consultType;

    /**
     *  问诊费用
     */
    @ApiModelProperty(value = "问诊费用",required = false)
    private String consultPrice;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private String creatorType;
}
