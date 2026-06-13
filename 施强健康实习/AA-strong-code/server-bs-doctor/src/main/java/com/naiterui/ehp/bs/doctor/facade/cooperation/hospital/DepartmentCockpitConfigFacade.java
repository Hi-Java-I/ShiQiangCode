package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentCockpitConfigInfoVO;
import java.util.List;


/**
 * @author Administrator
 */
public interface DepartmentCockpitConfigFacade {

    /**
     * 根据科室名称获取科室信息列表
     * @param ucUserId 用户ID
     * @param departmentName 部门名称
     * @return  List<DepartmentConfigInfoVO>
     */
    List<DepartmentCockpitConfigInfoVO> getHospitalDepartmentList(Long ucUserId, String departmentName);
}
