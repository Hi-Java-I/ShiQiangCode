package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/21
 * @Description:
 */
@Data
public class SalesTiledVO {
    @ExcelIgnore
    private Long departmentId;
    @ExcelIgnore
    private Long doctorId;
    @ExcelIgnore
    private Long cityId;
    /**
     * 开始时间
     */
    @ExcelIgnore
    private String dateGte;
    /**
     * 结束时间
     */
    @ExcelIgnore
    private String dateLte;

    @ExcelProperty(value = "区域", index = 0)
    private String egion = "";

    /**
     * 代表名字
     */
    @ExcelProperty(value = "员工", index = 1)
    private String representName = "";
    
    @ExcelProperty(value = "客户姓名", index = 2)
    private String doctorName ="";

    /**
     * 医生医院
     */
    @ColumnWidth(25)
    @ExcelProperty(value = "单位", index = 3)
    private String unitName ="";

    @ExcelProperty(value = "省份", index = 4)//TODO 根据cityId处理    
    private String proviceName = "";

    @ExcelProperty(value = "城市", index = 5)//TODO 根据cityId处理
    private String cityName = "";

    @ColumnWidth(18)
    @ExcelProperty(value = "备案是否成功", index = 6)
    private String recordStatusStr = "";

    @ColumnWidth(35)
    @ExcelProperty(value = "备案通过时间", index = 7)
    private String recordedTime = "";
    
    @ColumnWidth(20)
    @ExcelProperty(value = "当期新增用户数", index = 8)
    private Long newBindPatientNum = 0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "总用户数", index = 9)
    private Long allBingingPatientNum = 0L;

    @ExcelProperty(value = "当期问诊数", index = 10)
    private Integer interviewNum = 0;

    /**
     * 总复诊数
     */
    @ExcelProperty(value = "当期复诊数", index = 11)
    private Integer allFollowUpNum = 0;

    /**
     * 总问诊费
     */
    @ExcelProperty(value = "当期问诊费（元）", index = 12)
    private String interviewSales = "0";
    
    @ExcelProperty(value = "当期开单数", index = 13)
    private Integer allRecomNum = 0;

    @ExcelProperty(value = "当期开单金额", index = 14)
    private String allRecomSales = "0";

    /**
     * 总处方客单价
     */
    @ExcelProperty(value = "当期开单客单价", index = 15)//TODO  allRecomSales/allRecomNum
    private String recomUnitPrice ="0";
    
    @ExcelProperty(value = "当期已购单数", index = 16)
    private Integer buyRecomNum = 0;

    @ExcelProperty(value = "当期已购金额", index = 17)
    private String buyRecomSales ="0";

    @ExcelProperty(value = "当期已购客单价", index = 18)//TODO buyRecomSales/buyRecomNum
    private String buyMedicationUnitPrice ="0";

    /**
     * 付款处方数/总处方数
     */
    @ExcelProperty(value = "当期开单转化率", index = 19)
    private String buyConversionRate ="0.00%";

    @ExcelProperty(value = "当期未购单数", index = 20)
    private Integer notBuyRecomNum = 0;

    @ExcelProperty(value = "当期未购金额", index = 21)
    private String notBuyRecomSales ="0";

    @ExcelProperty(value = "当期未购客单价", index = 22)
    private String notBuyMedicationUnitPrice ="0";

    @ColumnWidth(21)
    @ExcelProperty(value = "当期全退服务数", index = 23)
    private Long currentPeriodAllChargebackNum =0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "当期全退金额", index = 24)
    private String currentPeriodAllChargebackAmount ="0";

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分退服务数", index = 25)
    private Long currentPeriodPartChargebackNum  =0L;

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分已退金额", index = 26)
    private String currentPeriodPartChargebackAmount ="0";

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分未退金额", index = 27)
    private String currentPeriodPartNoChargebackAmount ="0";

    
    @ExcelProperty(value = "当期复购患者数", index = 28)
    private Integer currentPeriodFollowUpNum = 0;

    @ExcelProperty(value = "上线起首单时间", index = 29)
    private String firstOrderTime = "";
}