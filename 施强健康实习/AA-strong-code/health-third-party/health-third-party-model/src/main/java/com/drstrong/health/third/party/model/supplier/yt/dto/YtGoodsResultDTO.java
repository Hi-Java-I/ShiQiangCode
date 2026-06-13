package com.drstrong.health.third.party.model.supplier.yt.dto;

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
 * @date 2023/7/13 11:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("英特的商品 响应值")
public class YtGoodsResultDTO implements Serializable {
    private static final long serialVersionUID = -9179340989999250993L;

    private List<YtGoodsDetailDTO> dataList;


    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("英特的商品详情")
    public static class YtGoodsDetailDTO implements Serializable {
        private static final long serialVersionUID = -7488101882971013786L;

        private String orgCode;

        private String code;

        private BigDecimal price;

        private BigDecimal stock;

        @ApiModelProperty("药品名称")
        private String medicineName;

        @ApiModelProperty("单位")
        private String unit;

        @ApiModelProperty("规格")
        private String spec;

        @ApiModelProperty("生产厂家")
        private String produceFactory;
    }
}
