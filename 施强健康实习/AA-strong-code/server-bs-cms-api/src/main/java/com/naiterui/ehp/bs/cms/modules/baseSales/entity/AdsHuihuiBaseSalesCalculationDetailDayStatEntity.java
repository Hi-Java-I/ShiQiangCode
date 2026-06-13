package com.naiterui.ehp.bs.cms.modules.baseSales.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 基础销售额变动明细表
 * </p>
 *
 * @author liping
 * @since 2023-02-13
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ads_huihui_base_sales_calculation_detail_day_stat")
public class AdsHuihuiBaseSalesCalculationDetailDayStatEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 茴茴明细表主键
     */
    private Long detailId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 部门id
     */
    private Long deptId;

    /**
     * 变动类型:0-不处理 1-加 2-减 3-覆盖
     */
    private Integer operator;

    /**
     * 基础销售额覆盖月份
     */
    private String salesMonth;

    /**
     * 0 个人基础销售额 1 部门基础销售额
     */
    private Integer salesType;

    /**
     * 变动金额
     */
    private BigDecimal modifySales;

    /**
     * 事件发生时间
     */
    private Date eventTime;


}
