package com.naiterui.ehp.bs.doctor.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BdSalesBO implements Serializable {

    /**
     * 销售额
     */
    private String sales;

    /**
     * 同资源前3个月销售额
     */
    private String three_month_ago_sales;

    /**
     * 同资源前12个月的销售额
     */
    private String last_year_sales;
}
