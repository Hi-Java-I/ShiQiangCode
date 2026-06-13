package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;
import lombok.ToString;

/**
 * @Auther: lw
 * @Date: 2020/5/24
 * @Description:
 */
@Data
@ToString
public class ProductSalesQueryVO {
    //按日查询
    public static final String DAY_TYPE = "0";
    //按月查询
    public static final String MONTH_TYPE = "1";
    //升序查询
    public static final String ORDER_ASC = "ascending";
    //降序查询
    public static final String ORDER_DESC = "descending";

    // 默认读取数据每次条数
    public static final Integer NUM = 1000;
    
    /**
     * 开始时间
     */
    private String dateGte;
    /**
     * 结束时间
     */
    private String dateLte;

    /**
     * 日期查询：0按日，1按月
     */
    private String dateType;
    
    /**
     * 当前页码
     */
    private Integer pageNo;
    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 药品名称模糊搜索
     */
    private String skuNameFilter;
    
    /**
     * 销量筛选开始
     */
    private String salesFilterStart;

    /**
     * 销量筛选结束
     */
    private String salesFilterEnd;

    /**
     * 销售额筛选
     */
    private String amountFilterStart;
    
    private String amountFilterEnd;

    /**
     * 医生处方数筛选
     */
    private String recomFilterStart;
    private String recomFilterEnd;
    /**
     * 购买处方数筛选
     */
    private String buyRecomStart;
    private String buyRecomEnd;

    /**
     * 销售价格
     */
    private String salePriceStart;
    private String salePriceEnd;
    
    private String orderByField;
    private String orderBy;

    /**
     * 药品属性Id
     */
    private Integer medicineAttributeId;
    
    /**
     * 药房/药店Id
     */
    private Long wpId;
    
    /**
     * 药房0，三方药店1
     */
    private Integer wpType;
    /**
     * 药房/药店名字
     */
    private String wpName;
    
    private Long deptId;
    
    private Integer agencyId;
}