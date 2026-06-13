package com.drstrong.health.imapi.domain.vo;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ConsultRecentlyVO
 * @Description 最近一次诊费信息
 * @Author xuchenkang
 * @Date 2024/6/25 10:15
 */
@Data
public class ConsultRecentlyVO implements Serializable {
    private static final long serialVersionUID = 202406251015523523L;

    /**
     *  最近一次问诊id
     */
    @ApiModelProperty(value = "问诊id",required = false)
    private String consultRecentlyId;

    /**
     *  最近一次问诊费用
     */
    @ApiModelProperty(value = "问诊费用",required = false)
    private String consultRecentlyPrice;
}
