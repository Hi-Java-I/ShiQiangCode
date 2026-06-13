package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel()
public class CureConsultDetailVO extends CureConsultVO {

    private Long leftSeconds;

    private Date consultOrderCreateTime;

    private String orderNo;

    private BigDecimal shouldPayAmount;

    private BigDecimal totalAmount;

    private BigDecimal realPayAmount;

    private Date payTime;

    private Integer payWay;

    private Date cancelTime;
}
