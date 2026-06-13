package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalServiceConfigDictDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalServiceConfigDictDO;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalServiceConfigDictService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 13:56
 * @author Administrator
 */
@Slf4j
@Service
public class CooperationHospitalServiceConfigDictServiceImpl extends ServiceImpl<CooperationHospitalServiceConfigDictDao, CooperationHospitalServiceConfigDictDO> implements CooperationHospitalServiceConfigDictService {

    /**
     * 根据字典类型获取数据字典列表
     * @param dictType 字段类型
     * @return List<CooperationHospitalServiceConfigDictDO>
     */
   @Override
   public List<CooperationHospitalServiceConfigDictDO> getConfigDictList(String dictType){
       LambdaQueryWrapper<CooperationHospitalServiceConfigDictDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalServiceConfigDictDO>()
               .eq(CooperationHospitalServiceConfigDictDO::getDelFlag, DelFlagEnum.NO.getValue())
               .eq(CooperationHospitalServiceConfigDictDO::getDictType, dictType);
       queryWrapper.orderByDesc(CooperationHospitalServiceConfigDictDO::getDictSort);
       return this.baseMapper.selectList(queryWrapper);
   }
}
