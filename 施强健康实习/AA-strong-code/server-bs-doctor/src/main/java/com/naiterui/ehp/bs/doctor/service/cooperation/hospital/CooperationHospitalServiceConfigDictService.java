package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalServiceConfigDictDO;

import java.util.List;

/**
 * @author Administrator
 */
public interface CooperationHospitalServiceConfigDictService extends IService<CooperationHospitalServiceConfigDictDO> {

    /**
     * 根据字典类型获取对应的
     * @param dictType
     * @return List<CooperationHospitalServiceConfigDictDO>
     */
    List<CooperationHospitalServiceConfigDictDO> getConfigDictList(String dictType);
}
