package com.naiterui.ehp.bs.cms.modules.represent.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.Data;

import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/19
 * @Description:
 */
@Data
public class InitDeptUserVO extends BaseRowModel {
    @ExcelProperty(value = "所在部门名字", index = 0)
    private String deptName;
    @ExcelProperty(value = "erpId", index = 1)
    private String erpId;
    @ExcelProperty(value = "职位名称", index = 2)
    private String title;
    @ExcelProperty(value = "管辖部门id", index = 3)
    private String manageDept;
    private Set<Long> manageDeptList;
}