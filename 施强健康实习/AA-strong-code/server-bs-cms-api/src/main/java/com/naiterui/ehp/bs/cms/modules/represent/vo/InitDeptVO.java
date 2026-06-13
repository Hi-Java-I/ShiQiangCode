package com.naiterui.ehp.bs.cms.modules.represent.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/11/19
 * @Description:
 */
@Data
public class InitDeptVO extends BaseRowModel {
    @ExcelProperty(value = "部门名字", index = 0)
    private String name;
    @ExcelProperty(value = "部门顺序", index = 1)
    private Integer orderNum;
    @ExcelProperty(value = "上级部门名称", index = 2)
    private String parentName;

}