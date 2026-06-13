package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.BaseDataDictVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalServiceConfigDictDO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigDictFacade;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalServiceConfigDictService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/2
 * Time: 9:42
 *
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationHospitalConfigDictFacadeImpl implements CooperationHospitalConfigDictFacade {

    @Resource
    private CooperationHospitalServiceConfigDictService cooperationHospitalServiceConfigDictService;

    /**
     * 根据字典类型获取对应的配置列表
     *
     * @param dictType 字段类型
     * @return List<BaseDataDictVO>
     */
    @Override
    public List<BaseDataDictVO> getBaseDataDictList(String dictType) {
        if (StringUtils.isEmpty(dictType)) {
            return Collections.emptyList();
        }

        List<CooperationHospitalServiceConfigDictDO> dictDOList = cooperationHospitalServiceConfigDictService.getConfigDictList(dictType) ;
        if (CollectionUtils.isEmpty(dictDOList)){
            return Collections.emptyList();
        }

        return dictDOList.stream().map(configDictDO->{
            BaseDataDictVO baseDataDictVO = new BaseDataDictVO();
            baseDataDictVO.setDictCode(configDictDO.getDictCode());
            baseDataDictVO.setDictName(configDictDO.getDictName());
            return baseDataDictVO;
        }).collect(Collectors.toList());
    }
}
