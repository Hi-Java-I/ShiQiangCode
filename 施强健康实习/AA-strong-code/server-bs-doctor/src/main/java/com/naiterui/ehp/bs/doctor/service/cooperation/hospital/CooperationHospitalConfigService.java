package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;

import java.util.List;

/**
 * 合作医院配置主信息
 *
 * @author lsx
 * @date 2023/03/19 14:48
 */
public interface CooperationHospitalConfigService extends IService<CooperationHospitalConfigDO> {

    /**
     * 批量保存
     *
     * @param cooperationHospitalConfigDOS
     */
    void saveBatchConfig(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOS);

    /**
     * 根据合作模式以及配置的id查询对应的配置列表
     * @param departmentIdList
     * @param configType
     * @return List<CooperationHospitalConfigDO>
     */
    List<CooperationHospitalConfigDO> getHospitalConfigListByDepartment(List<Long> departmentIdList, Integer configType);

    /**
     * 根据合作模式以及配置的id查询对应的配置列表
     * @param configIdList
     * @param configType
     * @return
     */
    List<CooperationHospitalConfigDO> getHospitalConfigList(List<Long> configIdList, Integer configType);

    /**
     * 根据医生ID查询
     *
     * @param doctorId
     * @return
     */
    List<CooperationHospitalConfigDO> findByDoctorId(Long doctorId);

    /**
     * 保存配置信息
     *
     * @param cooperationHospitalConfigDO
     */
    void saveConfig(CooperationHospitalConfigDO cooperationHospitalConfigDO);

    /**
     * 查询配置信息
     *
     * @param id
     * @return
     */
    CooperationHospitalConfigDO findById(Long id);

    /**
     * 根据医院id查询对应的配置信息
     * @param hospitalId 医院id
     * @return List<CooperationHospitalConfigDO>
     */
    List<CooperationHospitalConfigDO> getCooperationHospitalConfigDOList(Long hospitalId);
    /**
     * 便捷配置信息
     *
     * @param cooperationHospitalConfigDO
     */
    void updateConfig(CooperationHospitalConfigDO cooperationHospitalConfigDO);

    /**
     * 根据真实医院查询（不包含个人合作模式的医院）
     *
     * @param realHospitalId
     * @return
     */
    CooperationHospitalConfigDO getByRealHospitalIdNotContainPersonalConfig(Long realHospitalId);

    /**
     * 根据医院查询（不包含个人合作模式的医院）
     *
     * @param realHospitalId
     * @return
     */
    CooperationHospitalConfigDO getByHospitalIdNotContainPersonalConfig(Long hospitalId);



    /**
     * 更新合作状态
     * @param id
     */
    void updateCompleteStatus(Long id);

    List<Long> getCooperationHospitalConfigByDoctorId(Long doctorId);
}
