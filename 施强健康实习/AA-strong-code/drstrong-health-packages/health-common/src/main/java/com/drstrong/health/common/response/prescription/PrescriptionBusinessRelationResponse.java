package com.drstrong.health.common.response.prescription;

import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class PrescriptionBusinessRelationResponse {

    @ApiModelProperty("业务类型4:推荐处方")
    private Integer businessType;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @ApiModelProperty("关联业务类型 1:协定方 4:推荐处方")
    private Integer relationBusinessType;

    @ApiModelProperty("关联业务编码")
    private String relationBusinessCode;

    @ApiModelProperty("药品数量")
    private Integer relationNum;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "推荐处方处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "用法用量")
    private UsageDosageVO usageDosage;

    @ApiModelProperty(value = "用法用量")
    private String usageDosageStr;

    @ApiModelProperty("有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty("处方信息")
    private PrescriptionVO prescriptionVO;
}
