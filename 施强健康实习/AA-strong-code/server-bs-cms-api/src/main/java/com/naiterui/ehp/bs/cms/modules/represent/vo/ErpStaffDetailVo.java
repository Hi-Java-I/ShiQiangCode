package com.naiterui.ehp.bs.cms.modules.represent.vo;

import cn.strong.erp.query.model.StaffDetailVo;
import lombok.Data;

import java.util.List;

@Data
public class ErpStaffDetailVo extends StaffDetailVo {

    private  Long representId;

    /**
     * 部门ID集合
     */
    private List<Integer> deptIds;
}
