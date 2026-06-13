package com.drstrong.health.assistant.cycle.msg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/11/13 09:41
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("全病程周期 处方详情的消息体")
public class CyclePrescriptionInfoMsg implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("处方实例类型,参照 PrescriptionTypeEnum")
    private Integer prescriptionTypeId;
}
