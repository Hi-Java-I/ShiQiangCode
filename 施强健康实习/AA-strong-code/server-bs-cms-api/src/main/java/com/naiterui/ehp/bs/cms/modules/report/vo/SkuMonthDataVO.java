package com.naiterui.ehp.bs.cms.modules.report.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import java.io.Serializable;

import lombok.Data;

/**
 * <pre>
 * 药品数据(月)
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/22 下午4:30
 * @since 1.0.0
 */
@Data
public class SkuMonthDataVO implements Serializable {
    private static final long serialVersionUID = -5077132561014694448L;

    @Excel(name = "药品名称", orderNum = "0", width = 50)
    private String skuName;
    @Excel(name = "销量", orderNum = "1")
    private Integer sales;
    @Excel(name = "销售额", orderNum = "2")
    private String amount;
    @Excel(name = "医生处方数", orderNum = "3")
    private Integer recomNum;
    @Excel(name = "购买处方数", orderNum = "4")
    private Integer buyRecomNum;
}
