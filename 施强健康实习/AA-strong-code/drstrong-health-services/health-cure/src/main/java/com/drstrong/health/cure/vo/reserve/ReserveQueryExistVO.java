package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
public class ReserveQueryExistVO implements Serializable {
    private static final long serialVersionUID = 202408131652523523L;

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "预约日期")
    private String reserveDateStr;

}
