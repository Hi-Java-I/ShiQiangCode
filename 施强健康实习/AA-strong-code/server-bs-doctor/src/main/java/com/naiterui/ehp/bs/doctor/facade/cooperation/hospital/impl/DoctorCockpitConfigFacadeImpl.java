package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.util.IdUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigJsonDTO;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.DoctorCockpitConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalCockpitsShowConfigService;
import com.naiterui.ehp.bs.doctor.utils.DateTimeFormatUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/2
 * Time: 14:39
 *
 * @author Administrator
 */
@Service
@Slf4j
public class DoctorCockpitConfigFacadeImpl extends BaseDataConfigHandler implements DoctorCockpitConfigFacade {

    @Resource
    private CooperationCommonConfigFacade cooperationCommonConfigFacade;

    @Resource
    private CooperationHospitalCockpitsShowConfigService cooperationHospitalCockpitsShowConfigService;

    @Override
    public List<DoctorCockpitConfigInfoVO> getDoctorInfoVOList(Long ucUserId, String doctorName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DOCTOR);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        configDOList = configDOList.stream().filter(x -> StringUtils.isNotEmpty(x.getConfigStr())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        List<Long> configIdList = configDOList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());
        Map<Long, List<CooperationHospitalCockpitsShowConfigDO>> cockpitsShowConfigDoMap = cooperationCommonConfigFacade.getHospitalCockpitsShowConfig(cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(configIdList,null, null));

        List<DoctorCockpitConfigInfoVO> doctorConfigInfoVOList = new ArrayList<>();
        boolean isMatchCondition = StringUtils.isNotEmpty(doctorName);
        configDOList.forEach(cooperationHospitalConfigDO -> {
            DoctorConfigJsonDTO doctorConfigJsonDTO = JSON.parseObject(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);

            DoctorCockpitConfigInfoVO doctorConfigInfoVO = null;
            if (isMatchCondition) {
                if (doctorConfigJsonDTO.getDoctorName().contains(doctorName.trim()) || doctorName.trim().contains(doctorConfigJsonDTO.getDoctorName())) {
                    doctorConfigInfoVO = new DoctorCockpitConfigInfoVO();
                    setDoctorConfigInfoVO(doctorConfigInfoVO, cooperationHospitalConfigDO, doctorConfigJsonDTO);
                }
            } else {
                doctorConfigInfoVO = new DoctorCockpitConfigInfoVO();
                setDoctorConfigInfoVO(doctorConfigInfoVO, cooperationHospitalConfigDO, doctorConfigJsonDTO);
            }

            if (Objects.nonNull(doctorConfigInfoVO)) {
                //驾驶舱配置的数据赋值
                doctorConfigInfoVO.setNoSelectedDoctorIdList(new ArrayList<>());
                if(Objects.nonNull(cockpitsShowConfigDoMap)) {
                    setConfigValue(doctorConfigInfoVO, cockpitsShowConfigDoMap.get(cooperationHospitalConfigDO.getId()));
                }
                doctorConfigInfoVOList.add(doctorConfigInfoVO);
            }
        });
        return doctorConfigInfoVOList;
    }


    /**
     * 返回封装的对象列表
     *
     * @param cooperationHospitalConfigDO 对象
     * @param doctorConfigJsonDTO         医生对象配置
     */
    private void setDoctorConfigInfoVO(DoctorCockpitConfigInfoVO doctorConfigInfoVO, CooperationHospitalConfigDO cooperationHospitalConfigDO, DoctorConfigJsonDTO doctorConfigJsonDTO) {
        if (Objects.isNull(doctorConfigInfoVO)) {
            doctorConfigInfoVO = new DoctorCockpitConfigInfoVO();
        }

        doctorConfigInfoVO.setDoctorId(cooperationHospitalConfigDO.getDoctorId());
        doctorConfigInfoVO.setDoctorName(doctorConfigJsonDTO.getDoctorName());
        doctorConfigInfoVO.setPhone(doctorConfigJsonDTO.getPhone());
        doctorConfigInfoVO.setConfigId(cooperationHospitalConfigDO.getId());
        doctorConfigInfoVO.setSerialNo(IdUtil.simpleUUID());
    }

    /**
     * 配置赋值
     *
     * @param doctorConfigInfoVO       医生配置信息
     * @param cockpitsShowConfigDOList 驾驶舱配置信息
     */
    private void setConfigValue(DoctorCockpitConfigInfoVO doctorConfigInfoVO, List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDOList) {
        if(CollectionUtils.isEmpty(cockpitsShowConfigDOList)){
            return;
        }

        Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDoOptional = cockpitsShowConfigDOList.stream().filter(x -> x.getConfigId().equals(doctorConfigInfoVO.getConfigId()))
                .findFirst();
        if (!cockpitsShowConfigDoOptional.isPresent()) {
            return;
        }

        CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = cockpitsShowConfigDoOptional.get();
        if(Objects.nonNull(cockpitsShowConfigDO.getCooperationDate())) {
            doctorConfigInfoVO.setCooperationDate(DateTimeFormatUtil.getLocalDateString(cockpitsShowConfigDO.getCooperationDate(), DateTimeFormatUtil.YYYY_MM_DD));
        }

        //配置未选择的医生信息
        if (StringUtils.isNotEmpty(cockpitsShowConfigDO.getDoctorIds()) && ChooseStatusEnum.NO.getCode().equals(cockpitsShowConfigDO.getHasCooperation())) {
            doctorConfigInfoVO.setNoSelectedDoctorIdList(Arrays.stream(cockpitsShowConfigDO.getDoctorIds().replace("[","").replace("]","").split(",")).map(Long::parseLong).collect(Collectors.toList()));
        }
    }
}
