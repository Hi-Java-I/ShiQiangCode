package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalInfoVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.ConfigInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigDTO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.HospitalConfigSimpleVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigPreviewLogRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigureInfoSearchRequest;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author lsx
 * @date 2024/03/19 15:55
 */
public interface CooperationHospitalConfigFacade {

    List<HospitalConfigSimpleVO> searchHospitalConfigure(ConfigureInfoSearchRequest configureInfoSearchRequest);


    /**
     * 个人合作模式存储，返回主键
     *
     * @param doctorConfigDTO
     */
    Long saveDoctorConfigInfo(DoctorConfigDTO doctorConfigDTO);


    /**
     * 个人合作模式查询
     *
     * @param id
     * @return
     */
    DoctorConfigDTO findDoctorInfo(Long id);

    /**
     * 医院、科室合作模式存储
     *
     * @param configInfoDTO
     */
    void saveHosdepConfigInfo(ConfigInfoDTO configInfoDTO);

    /**
     * 查询所有科室icon
     *
     * @return
     */
    List<String> findAllIcon();

    /**
     * 更新完成状态
     * @param id
     */
    void updateCompleteStatus(Long id);

    /**
     * 个人合作模式预览
     * @param id
     * @return
     */
    DoctorInfoVO previewDoctorInfo(Long id);

    /**
     * 预览日志埋点
     * @param configPreviewLogRequest
     */
    void recordPreviewLog(ConfigPreviewLogRequest configPreviewLogRequest);

    /**
     * 医院、科室合作模式详情
     * @param id
     * @return
     */
    ConfigInfoDTO findConfigInfo(Long realHospitalId);

    List<ErpDepartmentVO> getSubDepartment();

    List<DoctorCooperationInfoResponse> getCooperationInfoByDoctorId(Long doctorId);

    Map<Long,List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest);

    List<CooperationHospitalDoctorInfoResponse> getCooperationHospitalDoctorInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest);

    /**
     * 根据医院id获取合作医院信息
     * @param hospitalId
     * @return
     */
    CooperationHospitalInfoDTO getCooperationHospitalByHospitalId(Long hospitalId);

    /**
     * 根据医院ID和部门ID获取合作部门信息
     * @param hospitalId  合作医院ID
     * @param departmentId 合作部门id
     * @return   部门信息
     */
    CooperationHospitalInfoDTO getCooperationDepartmentByHospitalIdAndDepartId(@RequestParam("hospitalId") Long hospitalId, @RequestParam("departmentId") Long departmentId);

    HospitalShippingAddressDTO getCooperationHospitalShippingAddress(Long hospitalId);

    HospitalShippingAddressDTO getHospitalShippingAddress(Long hospitalId);
}
