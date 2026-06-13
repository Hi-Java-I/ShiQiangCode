package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@ApiModel(value = "联合处方")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UnionPrescriptionInfoDTO implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "协定方编号、推荐处方编号")
    private String prescriptionSn;

    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ApiModelProperty("剂量类型(1-配方颗粒,2-丸剂,3-粉剂)")
    private Integer dosageType;

    @ApiModelProperty("剂量类型名称")
    private String dosageTypeStr;

    @ApiModelProperty("协定方图标信息")
    private String iconInfo;

    @ApiModelProperty(value = "数量")
    private Integer num;

    @ApiModelProperty(value = "用法用量")
    private Usage usage;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;

    @ApiModelProperty(value = "药品列表(推荐处方时候使用)")
    private List<RecomItemParamVO> items;
}
