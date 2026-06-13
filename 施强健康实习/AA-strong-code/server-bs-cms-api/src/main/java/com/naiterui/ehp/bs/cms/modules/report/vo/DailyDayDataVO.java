package com.naiterui.ehp.bs.cms.modules.report.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import java.io.Serializable;

import lombok.Data;

/**
 * <pre>
 * 日常(日)数据
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午6:08
 * @since 1.0.0
 */
@Data
public class DailyDayDataVO implements Serializable {
    private static final long serialVersionUID = -4662539068954795192L;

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
    @Excel(name = "认证状态", orderNum = "5")
    private String status;
    @Excel(name = "备案状态", orderNum = "6")
    private String recordStatus;
    @Excel(name = "总绑定患者数", orderNum = "7")
    private Integer personalPatientNum;
}
