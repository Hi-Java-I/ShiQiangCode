package com.drstrong.health.common.response.newfivedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/20 20:04
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生端五项数据配置化的响应值")
public class MyDataDoctorByConfigResponse implements Serializable {
    private static final long serialVersionUID = -8288720538651042108L;

    @ApiModelProperty("业务code")
    private Integer businessCode;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("数据值")
    private String dataValue;
}
