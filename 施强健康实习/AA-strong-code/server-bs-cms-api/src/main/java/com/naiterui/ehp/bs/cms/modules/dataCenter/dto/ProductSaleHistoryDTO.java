package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/10/19
 * @Description:
 */
@Data
public class ProductSaleHistoryDTO {

    /**
     * 药品价格
     */
    PageVO<ProductSaleHistoryTimeDTO> saleHistoryPage;

    /**
     * 药品通用名
     */
    private String skuProductName;
}