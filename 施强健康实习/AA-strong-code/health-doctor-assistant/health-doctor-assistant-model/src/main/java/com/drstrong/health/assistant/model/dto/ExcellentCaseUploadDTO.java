package com.drstrong.health.assistant.model.dto;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
public class ExcellentCaseUploadDTO {

    public static final Set<String> EXCEL_HEADER = CollectionUtil.newHashSet("健管ERP", "工单ID", "背景", "内容", "结果", "价值");

    @ExcelIgnore
    public static int EXCEL_MAX_NUM = 1000;

    @ApiModelProperty(value = "健管ERP")
    @ExcelProperty("健管ERP")
    private String daErpId;

    @ApiModelProperty(value = "工单ID")
    @ExcelProperty("工单ID")
    private String workOrderId;

    @ApiModelProperty(value = "背景")
    @ExcelProperty("背景")
    private String caseBackground;

    @ApiModelProperty(value = "内容")
    @ExcelProperty("内容")
    private String caseContent;

    @ApiModelProperty(value = "结果")
    @ExcelProperty("结果")
    private String caseResult;

    @ApiModelProperty(value = "价值")
    @ExcelProperty("价值")
    private String caseValue;
}
