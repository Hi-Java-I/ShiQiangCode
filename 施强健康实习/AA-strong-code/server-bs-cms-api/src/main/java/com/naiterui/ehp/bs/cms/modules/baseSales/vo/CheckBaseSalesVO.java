package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import com.naiterui.ehp.bs.cms.modules.baseSales.constants.BaseSalesConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/6
 */
@Data
public class CheckBaseSalesVO {

    @ApiModelProperty(value = "批次号")
    private String excelBatchId;

    @ApiModelProperty(value = "行号")
    private Integer lineId;

    @ApiModelProperty(value = "ERP编号")
    private String erpId;

    @ApiModelProperty(value = "BD姓名")
    private String staffName;

    @ApiModelProperty(value = "基础销售额")
    private String baseSales;

    @ApiModelProperty(value = "基础销售额类型：1-个人，2-部门")
    private Integer baseSalesType;

    @ApiModelProperty(value = "部门编号（导入部门负责人基础销售额才有）")
    private String deptCode = "";

    @ApiModelProperty(value = "部门名称（导入部门负责人基础销售额才有）")
    private String deptName = "";

    @ApiModelProperty(value = "校验结果标识 0-失败，1-成功，默认失败，校验成功修改为成功")
    private Integer checkType = BaseSalesConstant.CHECK_TYPE_FAIL;

    @ApiModelProperty(value = "校验结果信息")
    private String checkResult;

    @ApiModelProperty(value = "导入结果 0-失败，1-成功，2-未导入，默认未导入")
    private Integer importResultType = BaseSalesConstant.IMPORT_TYPE_DEFAULT;

    @ApiModelProperty(value = "导入结果信息")
    private String importResult;

    @ApiModelProperty(value = "操作人Id")
    private Long operationId;

}
