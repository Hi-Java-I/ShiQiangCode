package com.drstrong.health.cure.vo.reserve;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class CureReserveTagVO implements Serializable {


    private static final long serialVersionUID = -2073540158865916332L;
    @ApiModelProperty(value = "日期")
    private String reserveDate;

    @ApiModelProperty(value = "复诊标签：1-高亮 2-置灰")
    private Integer reserveTag;

}
