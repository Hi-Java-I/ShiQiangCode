package com.naiterui.ehp.bs.recommend.vo.chinese.req.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "药品详情")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicineDetail implements Serializable {
    private static final long serialVersionUID = 431887362314223078L;

    @ApiModelProperty(value = "药品ID")
    @NotNull(message = "药品ID不能为空")
    private Long id;

    @ApiModelProperty(value = "编码")
    private String code;

    @ApiModelProperty(value = "药材名称")
    @NotBlank(message = "药材名称不能为空")
    private String name;

    @ApiModelProperty(value = "当量")
    @DecimalConvert
    private BigDecimal coefficient;

    @ApiModelProperty(value = "克数")
    @DecimalConvert
    private BigDecimal gram;

    @ApiModelProperty(value = "饮片剂量克数")
    @NotNull(message = "饮片剂量克数不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    private BigDecimal decoctionGram;

    @ApiModelProperty(value = "毫克数")
    private BigDecimal decoctionMilliGram;

    @ApiModelProperty(value = "价格")
    @NotNull(message = "价格不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    private BigDecimal price;

    @ApiModelProperty(value = "每克价格")
    @NotNull(message = "每克价格不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    private BigDecimal gramPrice;

    @ApiModelProperty(value = "此药材乘以帖数后总价 单位分")
    private BigDecimal totalPrice;


    public BigDecimal getDecoctionMilliGram() {
        return decoctionGram.multiply(new BigDecimal("1000"));
    }
}
