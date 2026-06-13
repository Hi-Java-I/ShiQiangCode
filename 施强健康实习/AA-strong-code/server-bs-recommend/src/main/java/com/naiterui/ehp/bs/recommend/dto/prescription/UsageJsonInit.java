package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author xushaohua
 */
@ApiModel(value = "诊断请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsageJsonInit implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "推荐处方IDs")
    private List<Long> prescriptionRecomIds;

    @ApiModelProperty(value = "校验标识  1-校验 0-处理")
    private Integer checkFlag = 1;

}
