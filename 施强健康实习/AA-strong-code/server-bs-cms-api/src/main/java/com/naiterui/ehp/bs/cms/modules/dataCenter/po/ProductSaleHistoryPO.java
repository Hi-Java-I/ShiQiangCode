package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/10/22
 * @Description:
 */
@Data
public class ProductSaleHistoryPO {
    /**
     * 修改日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdAt;

    /**
     * 修改价格
     */
    private String salePrice;


    /**
     * 药品通用名
     */
    private String skuProductName;
}