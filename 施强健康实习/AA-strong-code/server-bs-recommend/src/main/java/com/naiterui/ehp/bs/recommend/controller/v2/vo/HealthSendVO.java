package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: zkp
 * @date: 2021/9/23
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(description = "健康辅助方消息发送参数")
public class HealthSendVO {

        @ApiModelProperty(value = "辅助方ID")
        private Long prescriptionId;

        @ApiModelProperty(value = "医生ID")
        private Long doctorId;

        @ApiModelProperty(value = "患者ID")
        private Long patientId;

        @ApiModelProperty(value = "辅助方商品详情")
        private String items;

        @ApiModelProperty(value = "总售价")
        private Integer totalPrice;

        @ApiModelProperty(value = "作废状态")
        private Integer invalid;

        @ApiModelProperty("患者是否购买标识 0-未购买 1-已购买")
        private Integer buyFlag;

        @ApiModelProperty("处方的过期时间(yyyy-MM-dd HH:mm:ss)")
        private String expireAt;

        @ApiModelProperty(value = "过期状态，0：有效，1：失效")
        private Integer expireStatus;

        @ApiModelProperty("患者姓名")
        private String patientName;

        @ApiModelProperty("患者性别")
        private Integer patientGender;

        @ApiModelProperty("患者年龄")
        private Integer patientAge;

        @ApiModelProperty("患者年龄单位")
        private String patientAgeUnit;

        @ApiModelProperty("联合处方编号")
        private String parentInstanceSn;

}
