package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import java.util.List;

/**
 * @author Administrator
 */
public interface CooperationHospitalCockpitsShowConfigService extends IService<CooperationHospitalCockpitsShowConfigDO> {

    /**
     * 根据配置id获取配置的列表
     * @param configIdList
     * @return List<CooperationHospitalCockpitsShowConfigDO>
     */
    List<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigList(List<Long> configIdList, List<Long> departmentIdList, Integer hasCooperation);

    /**
     * 根据驾驶舱配置读取相应的数据
     * @param configIdList 配置id集合
     * @return List<CooperationHospitalCockpitsShowConfigDO>
     */
    List<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigList(List<Long> configIdList);

    /**
     * 根据主键id集合删除驾驶舱数据
     * @param idList id集合列表
     */
    void deleteCooperationHospitalCockpits(List<Long> idList);
    /**
     * 根据配置id集合、科室id集合删除已存在的配置数据
     * @param configIdList
     * @param departmentIdList
     * @param configType
     */
    void deleteCooperationHospitalCockpits(List<Long> configIdList, List<Long> departmentIdList, Integer configType);
}
