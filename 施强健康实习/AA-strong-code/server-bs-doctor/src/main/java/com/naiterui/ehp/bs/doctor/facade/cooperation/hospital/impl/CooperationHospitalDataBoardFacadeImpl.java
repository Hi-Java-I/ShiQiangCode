package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.StringUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalInfoVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigJsonDTO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDataBoardFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/29
 * Time: 10:00
 *
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationHospitalDataBoardFacadeImpl extends BaseDataConfigHandler implements CooperationHospitalDataBoardFacade {

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Override
    public List<HospitalInfoVO> getHospitalInfoList(Long ucUserId, String searchHospitalName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //根据医院id进行分组
        Map<Long, List<CooperationHospitalConfigDO>> hospitalMap = configDOList.stream().collect(Collectors.groupingBy(CooperationHospitalConfigDO::getHospitalId));

        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureBOList = getHospitalConfigureBOList(hospitalIdList, searchHospitalName, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }

        return hospitalConfigureBOList.stream().map(hospitalConfigureBO -> {
            HospitalInfoVO hospitalInfoVO = new HospitalInfoVO();
            hospitalInfoVO.setHospitalId(hospitalConfigureBO.getHospitalId());
            hospitalInfoVO.setHospitalName(hospitalConfigureBO.getHospitalName());

            List<CooperationHospitalConfigDO> tempConfigList = hospitalMap.get(hospitalConfigureBO.getHospitalId());
            if (CollectionUtils.isNotEmpty(tempConfigList)) {
                Optional<CooperationHospitalConfigDO> hospitalConfigOptional = tempConfigList.stream().findFirst();
                hospitalConfigOptional.ifPresent(cooperationHospitalConfigDO -> {
                    hospitalInfoVO.setConfigId(hospitalConfigOptional.get().getId());
                    //返回真实的医院id
                    hospitalInfoVO.setRealHospitalId(hospitalConfigOptional.get().getRealHospitalId());
                });
            }
            return hospitalInfoVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取医院对应的科室列表
     *
     * @param ucUserId             当前登录用户Id
     * @param searchDepartmentName cha
     * @return List<DepartmentInfoVO>
     */
    @Override
    public List<DepartmentInfoVO> getHospitalDepartmentList(Long ucUserId, String searchDepartmentName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DEPARTMENT);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //根据医院id进行分组
        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureBOList = getHospitalConfigureBOList(hospitalIdList, org.apache.commons.lang3.StringUtils.EMPTY, ConfigTypeEnum.TYPE_HOSPITAL);
        Map<Long, List<HospitalConfigureBO>> hospitalMap = hospitalConfigureBOList.stream().collect(Collectors.groupingBy(HospitalConfigureBO::getHospitalId));
        Map<Long, List<CooperationHospitalConfigDO>> hospitalConfigMap = configDOList.stream().collect(Collectors.groupingBy(CooperationHospitalConfigDO::getHospitalId));

        //获取合作医院科室配置
        List<CooperationHospitalConfigureDO> departmentConfigureDoList = cooperationHospitalConfigureService.getHospitalAndConfigureList(hospitalIdList, ConfigTypeEnum.TYPE_DEPARTMENT.getCode());
        if (CollectionUtils.isEmpty(departmentConfigureDoList)) {
            return Collections.emptyList();
        }

        List<DepartmentConfigureBO> departmentConfigureBoList = departmentConfigureDoList.stream().filter(cooperationHospitalConfigureDO -> Objects.equals(cooperationHospitalConfigureDO.getConfigureType(), ConfigTypeEnum.TYPE_DEPARTMENT.getCode()))
                .map(cooperationHospitalConfigureDO -> {
                    DepartmentConfigureBO departmentConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class);
                    departmentConfigureBO.setHospitalId(cooperationHospitalConfigureDO.getHospitalId());
                    return departmentConfigureBO;
                }).collect(Collectors.toList());

        if (!StringUtils.isEmpty(searchDepartmentName)) {
            searchDepartmentName = searchDepartmentName.trim();
            String finalSearchDepartmentName = searchDepartmentName;
            departmentConfigureBoList = departmentConfigureBoList.stream().filter(x -> x.getName().contains(finalSearchDepartmentName) || finalSearchDepartmentName.contains(x.getName())).collect(Collectors.toList());
        }

        return departmentConfigureBoList.stream().map(departmentConfigureBO -> {
            DepartmentInfoVO departmentInfoVO = new DepartmentInfoVO();
            departmentInfoVO.setDepartmentId(departmentConfigureBO.getId());
            departmentInfoVO.setDepartmentName(departmentConfigureBO.getName());
            departmentInfoVO.setHospitalId(departmentConfigureBO.getHospitalId());

            CooperationHospitalConfigDO cooperationHospitalConfigDO = getCooperationHospitalConfigDO(hospitalConfigMap.get(departmentConfigureBO.getHospitalId()));
            departmentInfoVO.setConfigId(Objects.nonNull(cooperationHospitalConfigDO) ? cooperationHospitalConfigDO.getId() : 0L);
            departmentInfoVO.setRealHospitalId(Objects.nonNull(cooperationHospitalConfigDO)? cooperationHospitalConfigDO.getRealHospitalId() : 0L);

            HospitalConfigureBO hospitalConfigureBO = getHospitalConfigureBO(hospitalMap.get(departmentConfigureBO.getHospitalId()));
            departmentInfoVO.setHospitalName(Objects.nonNull(hospitalConfigureBO) ? hospitalConfigureBO.getHospitalName() : org.apache.commons.lang3.StringUtils.EMPTY);
            return departmentInfoVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DoctorSimpleInfoVO> getDoctorInfoList(Long ucUserId, String searchDoctorName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DOCTOR);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        List<DoctorSimpleInfoVO> doctorSimpleInfoVOList = new ArrayList<>();
        configDOList.forEach(cooperationHospitalConfigDO -> {
            DoctorSimpleInfoVO doctorSimpleInfoVO = getDoctorSimpleInfoVO(cooperationHospitalConfigDO, searchDoctorName);
            if (Objects.nonNull(doctorSimpleInfoVO)) {
                doctorSimpleInfoVOList.add(doctorSimpleInfoVO);
            }
        });
        return doctorSimpleInfoVOList;
    }

    /**
     * 获取医生详情信息
     *
     * @param cooperationHospitalConfigDO 配置详情
     * @param searchDoctorName            搜索名称
     * @return DoctorSimpleInfoVO
     */
    private DoctorSimpleInfoVO getDoctorSimpleInfoVO(CooperationHospitalConfigDO cooperationHospitalConfigDO, String searchDoctorName) {
        if (StringUtils.isEmpty(cooperationHospitalConfigDO.getConfigStr())) {
            return null;
        }

        DoctorConfigJsonDTO doctorConfigJsonDTO = JSON.parseObject(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);
        if (Objects.isNull(doctorConfigJsonDTO)) {
            return null;
        }

        if (!StringUtils.isEmpty(searchDoctorName)) {
            if (doctorConfigJsonDTO.getDoctorName().contains(searchDoctorName.trim()) || searchDoctorName.trim().contains(doctorConfigJsonDTO.getDoctorName())) {
                return getDoctorInfoValue(cooperationHospitalConfigDO, doctorConfigJsonDTO);
            }
            return null;
        }
        return getDoctorInfoValue(cooperationHospitalConfigDO, doctorConfigJsonDTO);
    }

    /**
     * 获取医生对象信息
     *
     * @param cooperationHospitalConfigDO 合作医院配置
     * @param doctorConfigJsonDTO         配置信息
     * @return DoctorSimpleInfoVO 医生对象
     */
    private DoctorSimpleInfoVO getDoctorInfoValue(CooperationHospitalConfigDO cooperationHospitalConfigDO, DoctorConfigJsonDTO doctorConfigJsonDTO) {
        DoctorSimpleInfoVO doctorSimpleInfoVO = new DoctorSimpleInfoVO();
        doctorSimpleInfoVO.setDoctorName(doctorConfigJsonDTO.getDoctorName());
        doctorSimpleInfoVO.setDoctorId(cooperationHospitalConfigDO.getDoctorId());
        doctorSimpleInfoVO.setConfigId(cooperationHospitalConfigDO.getId());
        doctorSimpleInfoVO.setHospitalId(cooperationHospitalConfigDO.getHospitalId());
        doctorSimpleInfoVO.setRealHospitalId(cooperationHospitalConfigDO.getRealHospitalId());
        doctorSimpleInfoVO.setPhone(doctorConfigJsonDTO.getPhone());
        return doctorSimpleInfoVO;
    }

    /**
     * 获取医院配置对象
     *
     * @param hospitalConfigureBOList 医院配置列表
     * @return HospitalConfigureBO 配置对象
     */
    private HospitalConfigureBO getHospitalConfigureBO(List<HospitalConfigureBO> hospitalConfigureBOList) {
        Optional<HospitalConfigureBO> hospitalConfigureOptional = hospitalConfigureBOList.stream().findFirst();
        return hospitalConfigureOptional.orElse(null);
    }

    /**
     * 获取配置医院的对象
     *
     * @param cooperationHospitalConfigDOList 科室配置对象
     * @return CooperationHospitalConfigDO
     */
    private CooperationHospitalConfigDO getCooperationHospitalConfigDO(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList) {
        Optional<CooperationHospitalConfigDO> hospitalConfigOptional = cooperationHospitalConfigDOList.stream().findFirst();
        return hospitalConfigOptional.orElse(null);
    }
}
