package com.naiterui.ehp.bs.recommend.vo.prescription;

import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @description：协定方药品信息VO
 * @author： pengbo
 * @create： 2023/12/21 17:26
 */
@Data
@ApiModel("协定方药品信息VO")
public class ChinesePrescriptionVO {
    @ApiModelProperty("处方编号")
    private String prescriptionSn;
    @ApiModelProperty("处方名称")
    private String prescriptionName;
    @ApiModelProperty("价格，单位：分")
    private BigDecimal price;
    @ApiModelProperty("剂型")
    private Integer dosageType;
    @ApiModelProperty("用法用量")
    private UsageDosageVO usageDosage;
    @ApiModelProperty("处方禁忌")
    private List<String> prescriptionTabooInfo;
}
