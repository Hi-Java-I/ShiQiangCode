package com.drstrong.health.third.party.model.supplier.zk.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/7/13 16:11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("振康商品信息的返回值")
public class ZkGoodsResultDTO implements Serializable {
    private static final long serialVersionUID = -7477078604579803237L;

    private String msg;

    private String code;

    private List<ZkGoodsDetailDTO> data;

    private String pageNo;

    private String pageSize;

    private Integer totalCount;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("振康商品详情")
    public static class ZkGoodsDetailDTO implements Serializable {
        private static final long serialVersionUID = 212184562442627676L;

        @ApiModelProperty("商品id")
        private String goodsId;

        @ApiModelProperty("条码")
        private String barCode;

        @ApiModelProperty("商品名")
        private String goodsName;

        @ApiModelProperty("商品规格")
        private String goodsType;

        @ApiModelProperty("商品单位")
        private String goodsUnit;

        @ApiModelProperty("通用名")
        private String goodsCurrentName;

        @ApiModelProperty("进货价")
        private BigDecimal purchasePrice;

        @ApiModelProperty("单价")
        private BigDecimal price;

        @ApiModelProperty("数量")
        private Integer availableqty;

        @ApiModelProperty("生产厂家")
        private String factoryName;

        @ApiModelProperty("生产日期")
        private String prodDate;

        @ApiModelProperty("有效期")
        private String invalidDate;

        @ApiModelProperty("批号")
        private String lotNo;

        @ApiModelProperty("批准文号")
        private String approveDocNo;

        @ApiModelProperty("生产地")
        private String proPlace;

        @ApiModelProperty("科室")
        private String ks;

        @ApiModelProperty("主治")
        private String sickness;

        @ApiModelProperty("用法用量")
        private String dosage;

        @ApiModelProperty("是否处方0是处方，1非处方甲类 2非处方乙类")
        private Integer otcFlag;

        @ApiModelProperty("0是否冷链 1为冷链")
        private Integer coldFlag;

        @ApiModelProperty("剂型")
        private String medicineType;

        @ApiModelProperty("药品类型")
        private String drugType;

        @ApiModelProperty("剂量单位；如：mg,g等")
        private String doseUnit;

        @ApiModelProperty("说明书 ps:该字段是大字段text类型，获取结果需要自己处理，html格式字段")
        private String instructions;

        @ApiModelProperty("病种")
        private String diseaseEntity;
    }
}
