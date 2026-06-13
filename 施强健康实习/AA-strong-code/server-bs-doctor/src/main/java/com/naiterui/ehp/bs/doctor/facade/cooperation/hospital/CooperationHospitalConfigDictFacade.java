package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.BaseDataDictVO;
import java.util.List;

/**
 * @author Administrator
 */
public interface CooperationHospitalConfigDictFacade {

    /**
     * 根据字典类型获取对应的基础数据配置列表
     * @param dictType
     * @return List<BaseDataDictVO>
     */
    List<BaseDataDictVO> getBaseDataDictList(String dictType);
}
