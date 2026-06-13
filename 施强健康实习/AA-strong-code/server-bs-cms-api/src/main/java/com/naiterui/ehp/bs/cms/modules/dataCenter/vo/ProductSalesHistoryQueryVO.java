package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import lombok.Data;
import lombok.ToString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Auther: lw
 * @Date: 2020/5/24
 * @Description:
 */
@Data
@ToString
public class ProductSalesHistoryQueryVO {
    //按日查询
    public static final String DAY_TYPE = "0";
    //按月查询
    public static final String MONTH_TYPE = "1";
    //升序查询
    public static final String ORDER_ASC = "ascending";
    //降序查询
    public static final String ORDER_DESC = "descending";

    private static final Logger LOGGER = LoggerFactory.getLogger(PageParamsVO.class);
    
    /**
     * 药品SKUId
     */
    private Long skuId;

}