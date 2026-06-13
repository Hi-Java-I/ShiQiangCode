package com.naiterui.ehp.bs.cms.modules.evaluation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @desc CMS 锦旗列表 VO
 *
 * @author xushaohua
 * @date 2022-8-13
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class PennantRewardRecordExcelVO implements Serializable {

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "用户ID", index = 0 )
    private Long pennantRewardRecordId;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "赠送人姓名", index = 1 )
    private String rewardName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生姓名", index = 2)
    private String doctorName;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生ID", index = 3 )
    private Long doctorId;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "互联网医院", index = 4 )
    private String agencyName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "支付金额", index = 5 )
    private BigDecimal pennantAmountString;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "支付时间/赠送时间", index = 6 )
    private Date payTime;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "订单号", index = 7 )
    private String orderNo;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "流水号", index = 8 )
    private String tradeNo;

}
