package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "推荐处方模板修改日志VO")
@Data
public class PrescriptionRecomHistoryVO implements Serializable {
    private static final long serialVersionUID = 129989936128801500L;

    @ApiModelProperty(value = "历史主键ID")
    private Long id;
    @ApiModelProperty(value = "推荐处方ID")
    private Long prescriptionRecomId;
    @ApiModelProperty(value = "历史版本号")
    private Integer historyVersion;
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",
            timezone = "GMT+8"
    )
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;
    @ApiModelProperty(value = "操作人")
    private String changedBy;
}
