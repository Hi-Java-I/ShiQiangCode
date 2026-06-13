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
 * @date 2024/11/13 10:41
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("全病程周期 补充诊疗记录的消息体")
public class MedicalRecordsInfoMsg implements Serializable {

    @ApiModelProperty("补充诊疗记录的 id")
    private String medicalRecordsId;
}
