package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/10/19
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSaleHistoryTimeDTO {
    /**
     * 修改日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdAt;

    /**
     * 修改价格
     */
    private String salePrice;
}