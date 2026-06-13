package com.naiterui.ehp.bs.cms.modules.baseSales.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 基础销售额快照表
 * </p>
 *
 * @author liping
 * @since 2023-02-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ads_huihui_base_sales_day_stat")
public class AdsHuihuiBaseSalesDayStatEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 部门id
     */
    private Long deptId;

    /**
     * 0 个人基础销售额 1 部门基础销售额
     */
    private Integer salesType;

    /**
     * 基础销售额
     */
    private Long baseSales;

    /**
     * 统计时间
     */
    private Date statDate;


}
