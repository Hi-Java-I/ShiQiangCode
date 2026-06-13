package com.naiterui.ehp.bs.cms.modules.sys.dto;

import lombok.Data;

import java.util.List;

@Data
public class DeptDTO {

    /**
     * 销售ID
     */
    private Long businessId;

    /**
     * 部门ID集合
     */
    private List<Long> deptIds;
}
