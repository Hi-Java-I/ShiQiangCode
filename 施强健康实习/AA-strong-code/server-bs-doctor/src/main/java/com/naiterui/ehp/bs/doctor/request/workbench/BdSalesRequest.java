package com.naiterui.ehp.bs.doctor.request.workbench;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @author chengliangliang
 */
@Data
public class BdSalesRequest implements Serializable {

    /**
     * 用户管辖的部门id列表
     */
    private List<Long> department_id;

    /**
     * 当前月份的第一天
     */
    private String statMonth;
}
