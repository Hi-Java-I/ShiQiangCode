package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/24
 * @Description:
 */
@Data
@ToString
public class EmployeeSalesQueryVO {
    //按日查询
    public static final String DAY_TYPE = "0";
    //按月查询
    public static final String MONTH_TYPE = "1";
    //升序查询
    public static final String ORDER_ASC = "ascending";
    //降序查询
    public static final String ORDER_DESC = "descending";
    // 默认读取数据每次条数
    public static final Integer NUM = 500;
    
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
     * 代表搜索
     */
    private String repreName;
    /**
     * 单位搜索
     */
    private String unitName;
    /**
     * 员工搜索
     */
    private String employName;
    /**
     * 商品搜索
     */
    private String skuName;
    /**
     * 省和市
     */
    private List<Long> cityIds;

    /**
     * 排序字段
     */
    private String orderByField;

    /**
     * 顺序
     */
    private String orderBy;
    
    /**
     * 销售额开始
     */
    private Long salesStart;
    /**
     * 销售额结束
     */
    private Long salesEnd;

    /**
     * 部门Id
     */
    private String deptId;
}