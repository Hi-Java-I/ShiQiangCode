package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 历史处方VO
 */
@Data
public class HistoryPrescriptionVO implements Serializable {
    private static final long serialVersionUID = -7171551033988873164L;
    @ApiModelProperty(value = "历史处方ID")
    private Long id;
    @ApiModelProperty(value = "历史处方名称")
    private String name;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "历史处方总金额")
    private String totalAmount;
    @ApiModelProperty(value = "药品列表")
    private List<Sku> skus;
    @ApiModelProperty(value = "历史处方时间（格式yyyy/MM/dd HH:mm）")
    private String timeDate;
    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;
}
