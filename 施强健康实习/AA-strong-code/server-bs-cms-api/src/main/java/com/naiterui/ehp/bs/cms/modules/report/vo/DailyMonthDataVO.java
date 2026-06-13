package com.naiterui.ehp.bs.cms.modules.report.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import java.io.Serializable;

import lombok.Data;

/**
 * <pre>
 * 日常(月)数据
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午6:08
 * @since 1.0.0
 */
@Data
public class DailyMonthDataVO implements Serializable {
    private static final long serialVersionUID = 5873735643457686880L;

    @Excel(name = "医生姓名", orderNum = "0")
    private String doctorName;
    @Excel(name = "新增绑定患者数", orderNum = "1")
    private Integer dayPersonalPatientNum;
    @Excel(name = "处方单数", orderNum = "2")
    private Integer recomNum;
    @Excel(name = "购买处方数", orderNum = "3")
    private Integer buyRecomNum;
    @Excel(name = "购买处方转化率", orderNum = "4")
    private String buyConversionRate;
}
