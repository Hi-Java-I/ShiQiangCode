package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DepartmentDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SearchDoctorInfoRequest;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/15 15:55
 */
public interface CooperationHospitalDoctorFacade {
    /**
     * 查询区域下所有的医生信息和科室概要信息
     *
     * @param areaId     区域id
     * @param hospitalId 医院id
     * @return 医院信息和医生信息
     * @author liuqiuyi
     * @date 2022/12/15 15:25
     */
    AreaDoctorInfoVO areaDoctorInfoQuery(Long areaId, Long hospitalId);

    /**
     * 根据参数查询具体某个科室的医生信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 17:08
     */
    DepartmentDoctorInfoVO departmentDoctorInfoQuery(Long areaId, Long hospitalId, Long departmentId);

    /**
     *  根据参数查询医生信息列表
     * @param searchDoctorInfoRequest
     * @return List<DoctorInfoVO>
     */
    List<DoctorInfoVO> getSearchDoctorInfoList(SearchDoctorInfoRequest searchDoctorInfoRequest);

    /**
     * 保存配置信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 18:00
     */
    void saveConfigureInfo(SaveConfigureInfoRequest saveConfigureInfoRequest);

    /**
     * 获取某个区域某个医院下所有的医生id
     *
     * @param areaId     区域id
     * @param hospitalId 医院id
     * @return 医生ucDoctorId
     * @author liuqiuyi
     * @date 2022/12/19 14:00
     */
    List<Long> queryDoctorIdByAreaIdAndHospitalId(Long areaId, Long hospitalId);
}
