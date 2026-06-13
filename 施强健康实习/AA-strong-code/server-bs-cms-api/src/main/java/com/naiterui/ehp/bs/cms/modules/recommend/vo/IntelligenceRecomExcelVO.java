package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class IntelligenceRecomExcelVO implements Serializable {

    private static final long serialVersionUID = -3158151167381625157L;

    @ExcelIgnore
    private Long diagnosisId;

    @ExcelProperty(value = "诊断", index = 0)
    @ColumnWidth(15)
    private String diagnosisName;

    @ExcelIgnore
    private Long recomId;

    @ExcelProperty(value = "推荐处方名称", index = 1)
    @ColumnWidth(16)
    private String recomName;

    @ExcelProperty(value = "累计开具次数（总）", index = 2)
    @ColumnWidth(18)
    private Long recomNum;

    @ExcelProperty(value = "累计开具次数（无修改）", index = 3)
    @ColumnWidth(18)
    private Long recomUnmodifyNum;

    @ExcelProperty(value = "累计开具次数（有修改）", index = 4)
    @ColumnWidth(18)
    private Long recomModifyNum;

    @ExcelProperty(value = "累计购买次数（总）", index = 5)
    @ColumnWidth(18)
    private Long recomBuyNum;

    @ExcelProperty(value = "累计购买次数（无修改）", index = 6)
    @ColumnWidth(18)
    private Long recomBuyUnmodifyNum;

    @ExcelProperty(value = "累计购买次数（有修改）", index = 7)
    @ColumnWidth(18)
    private Long recomBuyModifyNum;

    @ExcelProperty(value = "累计开具金额（总）", index = 8)
    @ColumnWidth(18)
    private BigDecimal recomSale;

    @ExcelProperty(value = "累计开具金额（无修改）", index = 9)
    @ColumnWidth(18)
    private BigDecimal recomUnmodifySale;

    @ExcelProperty(value = "累计开具金额（有修改）", index = 10)
    @ColumnWidth(18)
    private BigDecimal recomModifySale;

    @ExcelProperty(value = "累计购买金额（总）", index = 11)
    @ColumnWidth(18)
    private BigDecimal recomBuySale;

    @ExcelProperty(value = "累计购买金额（无修改）", index = 12)
    @ColumnWidth(18)
    private BigDecimal recomBuyUnmodifySale;

    @ExcelProperty(value = "累计购买金额（有修改）", index = 13)
    @ColumnWidth(18)
    private BigDecimal recomBuyModifySale;

}
