package com.naiterui.ehp.bs.recommend.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description PrescriptionInfoVO
 * @since 2025/7/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionSimpleInfo {

    @ApiModelProperty("父处方笺编号(历史处方使用子处方编号)")
    private String serialNumber;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("复诊时间")
    private String revisitTime;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("开方时间")
    private LocalDateTime createTime;

    @ApiModelProperty("药品")
    private List<MedicineDetailVO> medicineDetailVOS;

    @ApiModelProperty("购买状态 0:未购 1:全部购买 3:部分购买")
    private Integer status;

    @ApiModelProperty("是否作废")
    private Boolean invalidFlag;

    @ApiModelProperty("是否过期")
    private Boolean expireFlag;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方商品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("用药周期")
        private Double drugCycle;

        @ApiModelProperty("用药周期单位")
        private String drugCycleUnit;

        @ApiModelProperty("用法用量")
        private String usageStr;

        @ApiModelProperty("剂型：1-配方颗粒 2-丸剂 3-粉剂 ,仅中药和协定方有值，中药默认为1-配方颗粒")
        private Integer dosageType;

        @ApiModelProperty("剂型描述")
        private String dosageTypeStr;
    }

    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "诊断对象")
    public static class DiagnosisVO implements Serializable {

        @ApiModelProperty(value = "诊断ID")
        private Long id;

        @ApiModelProperty(value = "诊断名称")
        private String name;

        @ApiModelProperty(value = "gb21诊断名称")
        private String gb21DiagnosisName;

        @ApiModelProperty(value = "诊断类型")
        private Integer diagnosisType;
    }
}
