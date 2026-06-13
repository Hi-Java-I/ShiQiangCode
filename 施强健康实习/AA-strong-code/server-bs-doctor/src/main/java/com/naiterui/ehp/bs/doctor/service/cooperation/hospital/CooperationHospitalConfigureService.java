package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.CooperationInfoDTO;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.List;
import java.util.stream.Stream;

/**
 * 合作医院配置信息
 *
 * @author liuqiuyi
 * @date 2022/12/15 14:48
 */
public interface CooperationHospitalConfigureService extends IService<CooperationHospitalConfigureDO> {

    /**
     * 保存或者修改
     *
     * @author liuqiuyi
     * @date 2022/12/15 18:59
     */
    void saveOrUpdateConfigureInfo(CooperationHospitalConfigureDO cooperationHospitalConfigureDO);

    /**
     * 根据区域id 和 医院id获取配置信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 15:37
     */
    HospitalConfigureBO getHospitalConfigureById(Long areaId, Long hospitalId);

    /**
     * 批量获取部门的配置信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 16:23
     */
    List<DepartmentConfigureBO> getDepartmentConfigureByIds(Long areaId, Long hospitalId, List<Long> departmentIds);

    /**
     * 获取部门的配置信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 16:23
     */
    DepartmentConfigureBO getDepartmentConfigureById(Long areaId, Long hospitalId, Long departmentId);

    /**
     * 查询医院名或科室名
     */
    MutablePair<List<HospitalConfigureBO>, List<DepartmentConfigureBO>> getByHospitalNameOrDepartmentNameOrOfficialAccountName(String hospitalName, String departmentName, String officialAccountName);


    /**
     * 批量查询医院
     */
    List<HospitalConfigureBO> getHospitalConfigureByIdList(List<Long> hospitalIdList, Integer configureType);



    /**
     * 根据医院和配置类型查询
     * @param hospitalId
     * @param configureType
     * @return
     */
    List<CooperationHospitalConfigureDO> findByHospitalIdAndConfigureType(Long hospitalId, Integer configureType);



    List<CooperationHospitalConfigureDO> getHospitalAndConfigureList(List<Long> hospitalIdList, Integer configureType);

    /**
     *
     * @param hospitalId 医院id
     * @param departmentId 科室id
     * @return List<CooperationHospitalConfigureDO>
     */
    List<CooperationHospitalConfigureDO> getHospitalAndConfigureList(Long hospitalId, Long departmentId);
    /**
     * 批量删除
     * @param longStream
     */
    void deleteByIds(List<Long> ids);

    /**
     * 根据医院ID查询
     * @param hospitalId
     * @return
     */
    List<CooperationHospitalConfigureDO> getByHospitalId(Long hospitalId);

    List<CooperationInfoDTO> getCooperationInfoByDoctorId(Long doctorId);

    CooperationHospitalDoctorInfoDO getCooperationHospitalDoctorInfoInfoByDoctorId(Long doctorId);
}
