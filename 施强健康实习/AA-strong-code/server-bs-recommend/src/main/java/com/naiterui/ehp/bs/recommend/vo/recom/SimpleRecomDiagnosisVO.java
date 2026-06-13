package com.naiterui.ehp.bs.recommend.vo.recom;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author lx
 * @date 2021/12/9 10:51
 */
@Data
public class SimpleRecomDiagnosisVO {

    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方")
    private Long recomType;

    @ApiModelProperty(value = "开方时间")
    @JsonFormat(pattern= "yyyy/MM/dd",timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;
}
