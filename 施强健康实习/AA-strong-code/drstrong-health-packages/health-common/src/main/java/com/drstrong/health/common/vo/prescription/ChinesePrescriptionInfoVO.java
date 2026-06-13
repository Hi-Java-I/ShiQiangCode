package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


@Data
@ApiModel(value = "中医处方扩展信息VO")
public class ChinesePrescriptionInfoVO implements Serializable {

    private static final long serialVersionUID = 5040517146870170233L;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "剂型")
    private Integer dosageType;

    @ApiModelProperty(value = "剂量类型名称")
    private String dosageTypeStr;

    @ApiModelProperty(value = "处方禁忌")
    private List<String> prescriptionTabooInfo;

    @ApiModelProperty(value = "推荐理由")
    private String recomReason;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "功效")
    private String efficacy;

    @ApiModelProperty(value = "适用人群")
    private String indications;

    @ApiModelProperty(value = "后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "处方图片地址")
    private String imageUrl;

    @ApiModelProperty(value = "医生使用人数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "价格，单位：元")
    private BigDecimal price;

    @ApiModelProperty(value = "是否允许查看剂量，0否 1是")
    private Integer dosagesShowState;

    @ApiModelProperty(value = "处方有效率是否展示 0否 1是")
    private Integer efficientShowState;

    @ApiModelProperty(value = "参考文献")
    private List<BibliographyVO> bibliography;

    @ApiModelProperty(value = "版本号")
    private Integer version;
}
