package com.drstrong.health.assistant.model.request;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/10/10 17:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("发送短信请求实体")
public class SendSmsRequest implements Serializable {
    @ApiModelProperty("发送类型 ：1：患者 2：医生")
    @NotNull(message = "发送类型不能为空")
    private Integer sendType;

    @ApiModelProperty("短信模板类型 例如：通用-提醒类")
    @NotBlank(message = "短信模板类型不能为空")
    private String sendTypeSnapshot;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("短信模板ID")
    @NotBlank(message = "短信模板不能为空")
    private String templateId;

    @ApiModelProperty("短信模板内容")
    private String templateName;

    @ApiModelProperty("接收人id")
    @NotNull(message = "接收人不能为空")
    private Long receivePersonId;

    @ApiModelProperty("接收人id")
    @NotNull(message = "接收人类型")
    private Integer receivePersonRole;

    @ApiModelProperty("发送人UcID")
    private Long sendPersonId;

    @ApiModelProperty("发送人角色")
    private Integer sendPersonRole;

    @ApiModelProperty("发送人")
    private String sendPerson;

    @ApiModelProperty("医生用户中心id")
    private Long doctorUcId;

    @ApiModelProperty("患者用户中心id")
    private Long patientUcId;

    @ApiModelProperty("短信链接唯一码")
    private String mid;

    @ApiModelProperty("短信变量")
    private JSONObject templateParas;

}
