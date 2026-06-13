package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/20 19:20
 */
@Data
public class LabelImportVO implements Serializable {
    /**
     * 调用接口返回成功code
     */
    public static final int CLIENT_SUCCESS_CODE = 200;


    /**
     * 限制20个字符：ERP编号，医生姓名
     */
    public static final int CHAR_LEN_TWENTY = 20;

    /**
     * 限制11个字符：医生手机号
     */
    public static final int CHAR_LEN_ELEVEN = 11;

    private Long id;

    @ApiModelProperty(value = "批次号")
    private String excelBatchId;

    @ApiModelProperty(value = "行号")
    private Integer lineId;

    private String labelId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生手机号")
    private String doctorPhone;

    @ApiModelProperty(value = "医生茴茴Id")
    private Long doctorId;

    @ApiModelProperty(value = "线下执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "校验结果标识 0-失败，1-成功")
    private Integer checkType = 0;

    @ApiModelProperty(value = "校验结果信息")
    private String checkResult;

    @ApiModelProperty(value = "导入结果 0-失败，1-成功")
    private Integer importResult = 0;

    @ApiModelProperty(value = "失败原因")
    private String errorResult;


    private Long operationId;
}
