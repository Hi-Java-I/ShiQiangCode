package com.naiterui.ehp.bs.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RecomSignExceptionBO {
    /**
     * 处方id
     */
    @ApiModelProperty(value = "处方id")
    private Long id;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 医生证件号
     */
    @ApiModelProperty(value = "医生证件号")
    private String idCard;

    /**
     * 药师id
     */
    @ApiModelProperty(value = "药师id")
    private Long pharmacistId;

    /**
     * 处方文件地址
     */
    @ApiModelProperty(value = "处方文件地址")
    private String recomFilePath;
}
