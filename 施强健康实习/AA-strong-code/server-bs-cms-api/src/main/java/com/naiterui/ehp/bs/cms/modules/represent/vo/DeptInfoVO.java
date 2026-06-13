package com.naiterui.ehp.bs.cms.modules.represent.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DeptInfoVO implements Serializable {


    private String name;

    private Long id;

    private Integer level;


}
