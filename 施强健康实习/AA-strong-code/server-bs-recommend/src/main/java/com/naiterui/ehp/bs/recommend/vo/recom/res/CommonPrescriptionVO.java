package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 常用处方VO
 */
@Data
public class CommonPrescriptionVO implements Serializable {
    private static final long serialVersionUID = 5743321943141361065L;
    @ApiModelProperty(value = "常用处方ID")
    private Long id;
    @ApiModelProperty(value = "常用处方名称")
    private String name;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "常用处方总金额")
    private String totalAmount;
    @ApiModelProperty(value = "药品列表")
    private List<Sku> skus;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
}
