package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDataConfigDO;

import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 14:56
 * @author Administrator
 */
public interface CooperationHospitalDataConfigService extends IService<CooperationHospitalDataConfigDO> {

    /**
     * 根据配置id列表获取数据配置
     * @param useType 使用类型
     * @param configType 合作类型
     * @return List<CooperationHospitalDataConfigDO>
     */
    List<CooperationHospitalDataConfigDO> getCooperationHospitalDataConfigList(Integer useType, Integer configType);

    /**
     *
     * @param configIdList 配置id集合
     * @param departmentIdList 科室id集合
     * @param configType 合作类型
     * @return List<CooperationHospitalDataConfigDO>
     */
    List<CooperationHospitalDataConfigDO> getCooperationHospitalDataConfigList(List<Long> configIdList, List<Long> departmentIdList, Integer configType);

    /**
     * 更新配置使用状态
     * @param configIdList 配置id集合
     * @param ucUserId 当前用户id
     * @param useType 使用类型
     * @param configType 合作类型
     * @param departmentIdList 科室id集合
     */
    void updateHospitalDataConfig(List<Long> configIdList, List<Long> departmentIdList, Long ucUserId,Integer useType, Integer configType);
}
