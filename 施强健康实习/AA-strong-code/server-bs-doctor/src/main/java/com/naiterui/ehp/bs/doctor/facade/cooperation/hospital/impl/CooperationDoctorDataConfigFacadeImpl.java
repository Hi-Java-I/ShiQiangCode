package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorInfoDataConfigVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigJsonDTO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationDoctorDataConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 15:56
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationDoctorDataConfigFacadeImpl extends BaseDataConfigHandler implements CooperationDoctorDataConfigFacade {

    @Override
    public List<DoctorInfoDataConfigVO> getDoctorDataConfigList(Long ucUserId, String doctorName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DOCTOR);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //获取未启用的医生配置列表
        configDOList = getNoUseDataConfigList(configDOList, ConfigTypeEnum.TYPE_DOCTOR);
        if(CollectionUtils.isEmpty(configDOList)){
            return Collections.emptyList();
        }
        return getDoctorInfoDataConfigList(doctorName, configDOList);
    }

    @Override
    public List<DoctorInfoDataConfigVO> getDoctorOpenRecordList(Long ucUserId, String doctorName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DOCTOR);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        configDOList = getUseDataConfigList(configDOList, ConfigTypeEnum.TYPE_DOCTOR);
        if(CollectionUtils.isEmpty(configDOList)){
            return Collections.emptyList();
        }
        return getDoctorInfoDataConfigList(doctorName, configDOList);
    }

    /**
     * 返回医生配置对象
     * @param doctorName 医生名称
     * @param configDOList 配置列表
     * @return List<DoctorInfoDataConfigVO>
     */
    private List<DoctorInfoDataConfigVO> getDoctorInfoDataConfigList(String doctorName, List<CooperationHospitalConfigDO> configDOList){
        List<DoctorInfoDataConfigVO> doctorInfoDataConfigList = new ArrayList<>();

        boolean isSearchDoctorName = StringUtils.isNotEmpty(doctorName);
        configDOList.forEach(cooperationHospitalConfigDO -> {
            DoctorConfigJsonDTO doctorConfigJsonDTO = JSON.parseObject(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);

            DoctorInfoDataConfigVO doctorInfoDataConfigVO = null;
            if(isSearchDoctorName){
                if(doctorConfigJsonDTO.getDoctorName().contains(doctorName)){
                    doctorInfoDataConfigVO = new DoctorInfoDataConfigVO();
                    setDoctorInfoValue(doctorInfoDataConfigVO, cooperationHospitalConfigDO, doctorConfigJsonDTO);
                }
            }else{
                doctorInfoDataConfigVO = new DoctorInfoDataConfigVO();
                setDoctorInfoValue(doctorInfoDataConfigVO, cooperationHospitalConfigDO, doctorConfigJsonDTO);
            }

            if(Objects.nonNull(doctorInfoDataConfigVO)){
                doctorInfoDataConfigList.add(doctorInfoDataConfigVO);
            }
        });
        return doctorInfoDataConfigList;
    }

    /**
     * 医生信息赋值
     * @param doctorInfoDataConfigVO 医生信息配置
     * @param cooperationHospitalConfigDO 合作医院对象
     * @param doctorConfigJsonDTO json对象
     */
    private void setDoctorInfoValue(DoctorInfoDataConfigVO doctorInfoDataConfigVO, CooperationHospitalConfigDO cooperationHospitalConfigDO, DoctorConfigJsonDTO doctorConfigJsonDTO){
        doctorInfoDataConfigVO.setDoctorId(cooperationHospitalConfigDO.getDoctorId());
        doctorInfoDataConfigVO.setConfigId(cooperationHospitalConfigDO.getId());
        doctorInfoDataConfigVO.setDoctorName(doctorConfigJsonDTO.getDoctorName());
        doctorInfoDataConfigVO.setPhone(doctorConfigJsonDTO.getPhone());
    }
}
