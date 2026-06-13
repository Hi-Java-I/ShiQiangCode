package com.drstrong.health.third.party.model.supplier.zk.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/7/12 17:22
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("振康商品库存对象")
public class ZkStockResultDTO {

    private String msg;

    private String code;

    private List<ZkStockDTO> data;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("振康商品库存对象")
    public static class ZkStockDTO {

        @ApiModelProperty("振康商品Id")
        private String goodsId;

        @ApiModelProperty("振康商品库存")
        private Integer availableqty;
    }
}
