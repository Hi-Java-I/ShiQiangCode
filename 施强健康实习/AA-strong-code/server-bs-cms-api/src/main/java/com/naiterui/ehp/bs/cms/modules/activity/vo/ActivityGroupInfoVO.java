package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
public class ActivityGroupInfoVO {

    @ApiModelProperty(value = "推荐处方模板名称")
    private String prescriptionRecomName;

    @ApiModelProperty(value = "临床诊断")
    private String diagnosis;

    @ApiModelProperty(value = "药品详情")
    private String skuNameListStr;

    @ApiModelProperty(value = "临观分组详情表ID")
    private Long activityGroupPatientDetailId;

    @ApiModelProperty(value = "活动模板主键ID")
    private Long activityTemplateId;

    @ApiModelProperty(value = "活动模板名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "临观活动分组名称")
    private String activityGroupName;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者UCID")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "BD姓名/erpSn")
    private String bdInfoStr;

    @ApiModelProperty(value = "活动状态：0:未开始/1:进行中/2:已结束 3:已下架")
    private Integer activityStatus;

    @ApiModelProperty(value = "随访计划id")
    private Long followupPlanId;

    @ApiModelProperty(value = "入组符合：0-已入组，1-未符合入组，2-待判定")
    private Integer effective;

    @ApiModelProperty(value = "病例状态：0-有效  1-无效  2-待判定")
    private Integer caseStatus;

    @ApiModelProperty(value = "患者在组状态：0-正常，-1-已退组")
    private Integer groupStatus;

    @ApiModelProperty(value = "患者在组状态：0-正常，1-到期退组，2-医生移除组，3-下架退组，4-发起售后退组，5-医助移除组，6-运营人员移除组")
    private String groupStatusReasonStr;

    @ApiModelProperty(value = "处方购买/上传病历时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date purchaseTime;

    @ApiModelProperty(value = "入组时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date joinGroupTime;

    @ApiModelProperty(value = "退组时间",required = false)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date quitGroupTime;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "提交量表时间/量表名称/量表结果分值")
    private List<String> surveySendDaVosStr;


    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "提交检查单时间/图片")
    private List<String> checklistInfosStr;

    @ApiModelProperty("入组方式:0-手动入组,1-自动入组")
    private Integer groupingMode;

    @ApiModelProperty("诊断信息")
    private List<String> diagnosisList;

    @ApiModelProperty("是否填写量表")
    private Boolean fillInSurveyFlag;

    @ApiModelProperty("是否上传检查单")
    private Boolean uploadCheckListFlag;
}
