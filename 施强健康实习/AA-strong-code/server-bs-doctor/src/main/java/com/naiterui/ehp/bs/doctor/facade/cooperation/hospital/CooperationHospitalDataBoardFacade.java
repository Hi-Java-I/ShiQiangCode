package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalInfoVO;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/29
 * Time: 9:59
 * @author Administrator
 */
public interface CooperationHospitalDataBoardFacade{

    /**
     * 模糊搜索获取医院列表
     * @param ucUserId
     * @param searchHospitalName
     * @return List<HospitalInfoVO>
     */
   List<HospitalInfoVO> getHospitalInfoList(Long ucUserId, String searchHospitalName);

    /**
     * 模糊搜索科室列表
     * @param ucUserId
     * @param searchDepartmentName
     * @return List<DepartmentInfoVO>
     */
    List<DepartmentInfoVO> getHospitalDepartmentList(Long ucUserId, String searchDepartmentName);

    /**
     * 查询医生列表信息
     * @param ucUserId
     * @param searchDoctorName
     * @return List<DoctorSimpleInfoVO>
     */
    List<DoctorSimpleInfoVO> getDoctorInfoList(Long ucUserId, String searchDoctorName);
}
