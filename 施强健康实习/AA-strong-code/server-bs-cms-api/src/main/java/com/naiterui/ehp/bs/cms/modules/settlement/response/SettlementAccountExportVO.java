package com.naiterui.ehp.bs.cms.modules.settlement.response;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.Date;

/**
 * 结算列表导出类
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/19
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class SettlementAccountExportVO implements Serializable {
    private static final long serialVersionUID = 4451229537389562113L;

    @ColumnWidth(10)
    @ExcelProperty(value = "医生ID", index = 0)
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名", index = 1)
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(15)
    @ExcelProperty(value = "手机号", index = 2)
    @ApiModelProperty("手机")
    private String mobile;

    @ColumnWidth(20)
    @ExcelProperty(value = "证件号", index = 3)
    @ApiModelProperty("证件号")
    private String idCard;

    @ColumnWidth(20)
    @ExcelProperty(value = "执业医院", index = 4)
    @ApiModelProperty("执业医院")
    private String hospitalName;

    @ColumnWidth(20)
    @ExcelProperty(value = "关联企业", index = 5)
    @ApiModelProperty("关联企业名称")
    private String agencyStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "意愿认证状态", index = 6)
    @ApiModelProperty("意愿认证状态描述")
    private String auditStatusStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "税务状态", index = 7)
    @ApiModelProperty("税务状态描述")
    private String taxStatusStr;

    @ColumnWidth(25)
    @ExcelProperty(value = "协议状态", index = 8)
    @ApiModelProperty("授权合作协议状态（导出用字段）")
    private String contractStatusStr;

    @ColumnWidth(25)
    @ExcelProperty(value = "合作关系", index = 9)
    @ApiModelProperty("合作关系")
    private String laborStatusStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "绑定销售ERP编号", index = 10)
    @ApiModelProperty("销售的erpId")
    private String erpId;

    @ColumnWidth(20)
    @ExcelProperty(value = "绑定销售", index = 11)
    @ApiModelProperty("绑定销售名称（导出用字段）")
    private String bdName;

    @ColumnWidth(20)
    @ExcelProperty(value = "销售所在部门", index = 12)
    @ApiModelProperty("销售所属部门")
    private String bdDept;

    @ColumnWidth(20)
    @ExcelProperty(value = "备案通过时间", index = 13)
    @ApiModelProperty("备案通过时间")
    private Date recordPassTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "更新时间", index = 14)
    @ApiModelProperty("更新时间")
    private Date updateTime;

    @ColumnWidth(30)
    @ExcelProperty(value = "最近一次操作日志", index = 15)
    @ApiModelProperty("最近一次操作日志")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    private String operateLog;
}
