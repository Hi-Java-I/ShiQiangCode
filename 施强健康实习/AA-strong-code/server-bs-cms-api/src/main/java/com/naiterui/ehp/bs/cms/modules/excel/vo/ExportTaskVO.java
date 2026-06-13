package com.naiterui.ehp.bs.cms.modules.excel.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 通用导出任务dto
 * @Version: 1.0
 */
@Data
public class ExportTaskVO {

    /**
     * 业务类型{@link com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum}
     */
    @NotNull(message = "业务类型不能为空")
    private Integer businessType;
    /**
     * 业务参数
     */
    private Object requestParam;
    /**
     * 创建人
     */
    @NotNull(message = "用户名不能为空")
    private String createBy;
    /**
     * 创建人ID
     */

    private Long createId;

    /**
     * 任务ID
     */
    private String taskId;

}
