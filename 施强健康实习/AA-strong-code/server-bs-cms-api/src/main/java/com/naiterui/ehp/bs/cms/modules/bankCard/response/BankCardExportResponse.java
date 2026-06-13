package com.naiterui.ehp.bs.cms.modules.bankCard.response;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.Date;

/**
 * 银行卡信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(description = "医生银行卡导出信息")
public class BankCardExportResponse implements Serializable {

    private static final long serialVersionUID = 6882299310533695404L;

    @ColumnWidth(10)
    @ExcelProperty(value = "医生ID", index = 0)
    @ApiModelProperty("医生Id")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名", index = 1)
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "执业医院", index = 2)
    @ApiModelProperty("执业医院")
    private String hospitalName;

    @ColumnWidth(20)
    @ExcelProperty(value = "互联网医院", index = 3)
    @ApiModelProperty("互联网医院")
    private String agencyName;

    @ColumnWidth(10)
    @ExcelProperty(value = "意愿认证状态", index = 4)
    @ApiModelProperty("意愿认证状态")
    private String auditStatusStr;

    @ColumnWidth(10)
    @ExcelProperty(value = "税务状态", index = 5)
    @ApiModelProperty("税务状态")
    private String taxStatusStr;

    @ColumnWidth(10)
    @ExcelProperty(value = "亲属卡授权协议", index = 6)
    @ApiModelProperty("合同状态")
    private String contractStatusStr;

    @ColumnWidth(10)
    @ExcelProperty(value = "银行卡类型", index = 7)
    @ApiModelProperty("银行卡类型描述")
    private String cardTypeStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "开户姓名", index = 8)
    @ApiModelProperty("开户姓名")
    private String name;

    @ColumnWidth(20)
    @ExcelProperty(value = "开户人证件号", index = 9)
    @ApiModelProperty("开户人证件号")
    private String idCard;

    @ColumnWidth(15)
    @ExcelProperty(value = "开户银行", index = 10)
    @ApiModelProperty("开户银行")
    private String bankName;

    @ColumnWidth(20)
    @ExcelProperty(value = "开户行", index = 11)
    @ApiModelProperty("开户行")
    private String branch;

    @ColumnWidth(20)
    @ExcelProperty(value = "银行卡号", index = 12)
    @ApiModelProperty("银行卡号")
    private String bankNum;

    @ColumnWidth(20)
    @ExcelProperty(value = "绑定银行卡时间", index = 13)
    @ApiModelProperty("绑卡时间")
    private Date createdAt;

    @ColumnWidth(10)
    @ExcelProperty(value = "绑定销售ERP编号", index = 14)
    @ApiModelProperty("绑定销售ERP编号")
    private String erpId;

    @ColumnWidth(20)
    @ExcelProperty(value = "销售姓名", index = 15)
    @ApiModelProperty("绑定销售")
    private String bd;

    @ColumnWidth(20)
    @ExcelProperty(value = "销售所属部门", index = 16)
    @ApiModelProperty("销售所属部门")
    private String bdDept;

    @ColumnWidth(20)
    @ExcelProperty(value = "销售所属大区", index = 17)
    @ApiModelProperty("销售所属大区")
    private String bdRegion;


}