package com.naiterui.ehp.bs.cms.modules.recommend.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/6
 */
@Data
public class PrescriptionRecomAuditResultExcelVO {

    @ExcelProperty("审核状态")
    private String auditStatusDesc;

    @ExcelProperty("审核备注")
    private String remark;

    @ExcelProperty("推荐处方名称")
    private String prescriptionName;

    @ExcelProperty("推荐处方ID")
    private Long id;

}
