package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(description = "标签分析")
public class LabelAnalysisVO implements Serializable {

    @ApiModelProperty(value = "医生Id")
    private Long doctorId ;
    @ApiModelProperty(value = "用户中心Id")
    private Long ucUserId;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "地区")
    private String cityName;
    @ApiModelProperty(value = "省份")
    private String provinceName;
    @ApiModelProperty(value = "科室")
    private String deptName;
    @ApiModelProperty(value = "性别")
    private String gender;
    @ApiModelProperty(value = "中药销售额")
    private BigDecimal cnSales;
    @ApiModelProperty(value = "新特商品销售额")
    private BigDecimal spSales;
    @ApiModelProperty(value = "健康用品销售额")
    private BigDecimal hlSales;
    @ApiModelProperty(value = "常用药销售额")
    private BigDecimal usSales;
    @ApiModelProperty(value = "已购服务数")
    private BigDecimal buyRecomCnt;
    @ApiModelProperty(value = "客单价")
    private BigDecimal unitPrice;
    @ApiModelProperty(value = "已退服务数")
    private Integer cancelCnt;
    @ApiModelProperty(value = "转化率")
    private BigDecimal conRate;
    @ApiModelProperty(value = "部分退服务数")
    private Integer partCancelCnt;
    @ApiModelProperty(value = "已购客单价")
    private BigDecimal buyUnitPrice;
    @ApiModelProperty(value = "新增患者数")
    private Integer patientCnt;
    @ApiModelProperty(value = "聊天数")
    private Integer interviewCnt;
    @ApiModelProperty(value = "聊天费")
    private BigDecimal interviewSales;
    @ApiModelProperty(value = "服务数")
    private Integer recomCnt;
}
