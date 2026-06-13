package com.drstrong.health.common.response.patient;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/7/8 19:36
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class LastPatientInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "处方患者姓名")
    private String recommendPatientName;

    @ApiModelProperty(value = "处方患者年龄")
    private Integer recommendPatientAge;

    @ApiModelProperty(value = "处方患者性别")
    private Integer recommendPatientGender;

    @ApiModelProperty(value = "处方创建时间")
    private Date recommendCreateTime;
}