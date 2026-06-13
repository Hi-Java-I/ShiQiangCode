package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/7
 * @Description:
 */
@Data
public class ProductSalesDTO {
    /**
     * 分页列表数据
     */
    private PageVO<ProductSalesExcelDTO> pageData;
    /**
     * 总销售额
     */
    private String totalSales = "0";
}