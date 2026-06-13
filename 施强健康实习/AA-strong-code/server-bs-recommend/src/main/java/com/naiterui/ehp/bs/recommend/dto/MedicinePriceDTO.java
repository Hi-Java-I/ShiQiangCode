package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description MedicinePriceDTO
 * @since 2023/11/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicinePriceDTO implements Serializable {

    private List<MedicineInfo> medicineInfoList;

    @ApiModelProperty("sku是否允许优惠(false表示无法参与活动优惠,价格返回都是店铺最新单价)")
    private Boolean allowDiscount = true;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MedicineInfo implements Serializable {

        private Long skuId;

        private Integer quantity;

    }
}
