package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentDataConfigVO;
import java.util.List;

/**
 * @author Administrator
 */
public interface CooperationDepartmentDataConfigFacade {

    /**
     * 根据ucUserId获取医院科室信息
     * @param ucUserId ucUserId
     * @param departmentName 部门名称
     * @return List<DepartmentDataConfigVO>
     */
    List<DepartmentDataConfigVO> getHospitalDepartmentDataConfigList(Long ucUserId ,String departmentName);

    /**
     * 根据 根据ucUserId获取医院科室信息
     * @param ucUserId ucUserId
     * @param departmentName 部门名称
     * @return List<DepartmentDataConfigVO>
     */
     List<DepartmentDataConfigVO> getDepartmentOpenRecordList(Long ucUserId ,String departmentName);
}


