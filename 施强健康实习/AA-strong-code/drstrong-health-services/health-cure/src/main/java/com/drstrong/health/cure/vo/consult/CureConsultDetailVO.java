package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@ApiModel()
@ToString(callSuper = true)
public class CureConsultDetailVO extends CureConsultVO {

    @ApiModelProperty("剩余时间，单位秒")
    private Long leftSeconds;

    @ApiModelProperty("下单时间")
    private Date consultOrderCreateTime;

    @ApiModelProperty("订单编号")
    private String orderNo;

    @Fen2Yuan
    @ApiModelProperty("应付金额")
    private Integer shouldPayAmount;

    @Fen2Yuan
    @ApiModelProperty("总金额")
    private Integer totalAmount;

    @Fen2Yuan
    @ApiModelProperty("实付金额")
    private Integer realPayAmount;

    @ApiModelProperty("支付时间")
    private Date payTime;

    @ApiModelProperty("支付方式")
    private Integer payWay;

    @ApiModelProperty("取消时间")
    private Date cancelTime;

    @ApiModelProperty("问诊剩余对话次数(-1表示无限次)")
    private Long remainTimes;

    @ApiModelProperty("病情描述弹窗提醒")
    private Boolean diseaseDescriptionRemind;

    @ApiModelProperty("病情描述入口")
    private Boolean diseaseDescriptionEntrance;

    @ApiModelProperty("咨询费用详情")
    private List<ConsultFeeDatail> consultFeeDatailList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("咨询费用详情")
    public static class ConsultFeeDatail implements Serializable {

        @ApiModelProperty("类型:1-咨询,2-续费")
        private Integer type;

        @Fen2Yuan
        @ApiModelProperty("金额")
        private Integer payAmount;

        @ApiModelProperty("操作时间")
        private Date createAt;
    }
}
