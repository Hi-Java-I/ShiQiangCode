package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xushaohua
 * @desc CMS 临观组列表 VO
 * @date 2023-4-18
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class ActivityGroupInfoExcelVO implements Serializable {

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "智能套餐名称")
    private String prescriptionRecomName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "处方详情")
    private String skuNameListStr;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "临床诊断")
    private String diagnosis;


    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "患者姓名 / 平台昵称")
    private String patientName;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "患者ID")
    private Long patientId;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生姓名")
    private String doctorName;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生ID")
    private Long doctorId;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "BD姓名/erpSn")
    @ExcelProperty(value = "BD姓名/erpSn")
    private String bdInfoStr;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "活动状态")
    private String activityStatusStr;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "入组状态")
    private String groupStatusStr;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "入组符合")
    private String effectiveStr;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "病例状态")
    private String caseStatusStr;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "处方购买/上传病历时间")
    private Date purchaseTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "入组时间")
    private Date joinGroupTime;

    @ApiModelProperty(value = "退组时间",required = false)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date quitGroupTime;

    @ApiModelProperty(value = "患者在组状态：0-正常，1-到期退组，2-医生移除组，3-下架退组，4-发起售后退组，5-医助移除组，6-运营人员移除组")
    private String groupStatusReasonStr;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "提交量表时间/量表名称/量表结果分值")
    private List<String> surveySendDaVosStr;


    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "提交检查单时间/图片")
    private List<String> checklistInfosStr;

}
