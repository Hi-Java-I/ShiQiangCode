package com.naiterui.ehp.bs.cms.modules.inner.service;

import com.naiterui.ehp.bp.bo.assistant.DoctorSalesDeptInterCollectBO;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/13
 * @Description:
 */
public interface AssistantService {
    /**
     * 获取部门数据
     * @param startDate
     * @param endDate
     * @param deptId
     * @param erpId
     */
    List<DoctorSalesDeptInterCollectBO> getRepresentDeptSales(String startDate, String endDate, Long deptId, String erpId, Integer type, String userName);

    /**
     * 判断员工是否为基层员工
     * @return erpId
     */
    Boolean getIsGrassrootsEmployee(String erpId);

    /**
     * 获取员工管辖部门下的所有人
     * @param erpId
     * @return
     */
    Set<String> getManageRepresentErpIds(String erpId);
}