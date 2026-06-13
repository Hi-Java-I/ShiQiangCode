package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentDataConfigVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDataConfigDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.UseStatusEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationDepartmentDataConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 15:41
 *
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationDepartmentDataConfigFacadeImpl extends BaseDataConfigHandler implements CooperationDepartmentDataConfigFacade {

    @Resource
    private CooperationCommonConfigFacade cooperationCommonConfigFacade;

    @Override
    public List<DepartmentDataConfigVO> getHospitalDepartmentDataConfigList(Long ucUserId, String departmentName) {
        //获取合作医院的用户权限配置
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DEPARTMENT);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //查询已启用的配置，再过滤掉启用的配置列表
        List<CooperationHospitalDataConfigDO> dataConfigDOList = getDepartmentDataConfigList(UseStatusEnum.OPEN.getCode(), ConfigTypeEnum.TYPE_DEPARTMENT);
        //获取未启用的配置列表
        return getDepartmentDataConfigVoList(configDOList, Boolean.FALSE, dataConfigDOList, departmentName);
    }

    @Override
    public List<DepartmentDataConfigVO> getDepartmentOpenRecordList(Long ucUserId, String departmentName) {
        //获取合作医院的用户权限配置
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DEPARTMENT);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //获取已启用的配置列表，直接查询已配置的列表,如果没有记录直接返回空对象
        List<CooperationHospitalDataConfigDO> cooperationHospitalDataConfigDOList = getDepartmentDataConfigList(UseStatusEnum.OPEN.getCode(), ConfigTypeEnum.TYPE_DEPARTMENT);
        if(CollectionUtils.isEmpty(cooperationHospitalDataConfigDOList)){
            return Collections.emptyList();
        }
        return getDepartmentDataConfigVoList(configDOList, Boolean.TRUE, cooperationHospitalDataConfigDOList, departmentName);
    }

    /**
     * @param configDOList 医院配置对象
     * @param isContain    是否包含
     * @return List<DepartmentDataConfigVO>
     */
    private List<DepartmentDataConfigVO> getDepartmentDataConfigVoList(List<CooperationHospitalConfigDO> configDOList, Boolean isContain, List<CooperationHospitalDataConfigDO> dataConfigDOList, String departmentName) {
        //获取医院下属的所有的部门配置
        List<CooperationHospitalConfigureDO> departmentConfigureDoList = getDepartmentConfigureDoList(configDOList, ConfigTypeEnum.TYPE_DEPARTMENT);
        if (CollectionUtils.isEmpty(departmentConfigureDoList)) {
            return Collections.emptyList();
        }

        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        //获取合作医院科室配置
        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationCommonConfigFacade.getHospitalConfigureBOList(hospitalIdList, org.apache.commons.lang3.StringUtils.EMPTY, ConfigTypeEnum.TYPE_HOSPITAL);
        Map<Long, List<CooperationHospitalConfigDO>> hospitalConfigMap = configDOList.stream().collect(Collectors.groupingBy(CooperationHospitalConfigDO::getHospitalId));


        //部门关键字过滤
        List<DepartmentConfigureBO> departmentConfigureBOList = getDepartmentConfigureBOList(departmentConfigureDoList, departmentName);
        if (CollectionUtils.isEmpty(departmentConfigureBOList)) {
            return Collections.emptyList();
        }

        List<DepartmentDataConfigVO> departmentDataConfigVOList = new ArrayList<>();
        configDOList.forEach(cooperationHospitalConfigDO -> {
            //获取当前医院对应的医院信息
            List<HospitalConfigureBO> departmentConfigureList = hospitalConfigureBOList.stream().filter(x -> x.getHospitalId().equals(cooperationHospitalConfigDO.getHospitalId())).collect(Collectors.toList());
            HospitalConfigureBO hospitalConfigureBO = getHospitalConfigureBO(departmentConfigureList, cooperationHospitalConfigDO.getHospitalId());

            //获取当前医院对应的部门信息
            Long departmentConfigId = getDepartmentConfigId(hospitalConfigMap.get(cooperationHospitalConfigDO.getHospitalId()));
            List<DepartmentConfigureBO> curDepartmentList = departmentConfigureBOList.stream().filter(x -> x.getHospitalId().equals(cooperationHospitalConfigDO.getHospitalId())).collect(Collectors.toList());
            departmentDataConfigVOList.addAll(getDepartmentDataConfigVO(curDepartmentList, isContain, dataConfigDOList, hospitalConfigureBO, departmentConfigId));

        });
        return departmentDataConfigVOList;
    }

    /**
     * 获取单个部门的配置
     * @param tempConfigList 部门配置列表
     * @return Long 配置id
     */
    private Long getDepartmentConfigId(List<CooperationHospitalConfigDO> tempConfigList) {
        if (CollectionUtils.isNotEmpty(tempConfigList)) {
            Optional<CooperationHospitalConfigDO> configDoOptional = tempConfigList.stream().findFirst();
            if (configDoOptional.isPresent()) {
                return configDoOptional.get().getId();
            }
        }
        return 0L;
    }


    /**
     * 返回符合条件的部门列表数据
     *
     * @param newDepartmentList   部门集合
     * @param hospitalConfigureBO 医院配置信息
     * @param configId            配置id
     * @return List<DepartmentDataConfigVO>
     */
    private List<DepartmentDataConfigVO> getDepartmentDataConfigVO(List<DepartmentConfigureBO> newDepartmentList, Boolean isContain, List<CooperationHospitalDataConfigDO> dataConfigDOList ,HospitalConfigureBO hospitalConfigureBO, Long configId) {

        if(CollectionUtils.isNotEmpty(dataConfigDOList)) {
            List<Long> configIdList = dataConfigDOList.stream().filter(x -> ConfigTypeEnum.TYPE_DEPARTMENT.getCode().equals(x.getConfigType()) && x.getConfigId() > 0).map(CooperationHospitalDataConfigDO::getConfigId).collect(Collectors.toList());
            List<Long> departmentIdList = dataConfigDOList.stream().filter(x -> ConfigTypeEnum.TYPE_DEPARTMENT.getCode().equals(x.getConfigType()) && x.getDepartmentId() > 0).map(CooperationHospitalDataConfigDO::getDepartmentId).collect(Collectors.toList());
            if (Boolean.TRUE.equals(isContain)) {
                //查询已启用的部门
                newDepartmentList = newDepartmentList.stream().filter(x -> departmentIdList.contains(x.getId()) && configIdList.contains(configId)).collect(Collectors.toList());
            } else {
                //查询未启用的部门
                newDepartmentList = newDepartmentList.stream().filter(x -> !departmentIdList.contains(x.getId())).collect(Collectors.toList());
            }
        }

        return newDepartmentList.stream().map(departmentConfigureBO -> {
            DepartmentDataConfigVO departmentDataConfigVO = new DepartmentDataConfigVO();
            departmentDataConfigVO.setDepartmentName(departmentConfigureBO.getName());
            departmentDataConfigVO.setDepartmentId(departmentConfigureBO.getId());

            departmentDataConfigVO.setHospitalId(0L);
            if (Objects.nonNull(hospitalConfigureBO)) {
                departmentDataConfigVO.setHospitalId(hospitalConfigureBO.getHospitalId());
                departmentDataConfigVO.setHospitalName(hospitalConfigureBO.getHospitalName());
            }
            departmentDataConfigVO.setConfigId(configId);
            return departmentDataConfigVO;
        }).collect(Collectors.toList());
    }

    /**
     * @param departmentConfigureDoList 部门配置集合
     * @param departmentName            部门名称
     * @return List<DepartmentConfigureBO>
     */
    private List<DepartmentConfigureBO> getDepartmentConfigureBOList(List<CooperationHospitalConfigureDO> departmentConfigureDoList, String departmentName) {
        List<DepartmentConfigureBO> departmentConfigureBOList = getDepartmentConfigureBOList(departmentConfigureDoList);
        if (StringUtils.isNotEmpty(departmentName)) {
            departmentConfigureBOList = departmentConfigureBOList.stream().filter(x -> x.getName().contains(departmentName.trim()) || departmentName.trim().contains(x.getName())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(departmentConfigureBOList)) {
                return Collections.emptyList();
            }
        }
        return departmentConfigureBOList;
    }


    /**
     * 获取单个医院的配置信息
     *
     * @param hospitalConfigureBOList 医院配置对象
     * @param hospitalId   医院id
     * @return HospitalConfigureBO
     */
    private HospitalConfigureBO getHospitalConfigureBO(List<HospitalConfigureBO> hospitalConfigureBOList, Long hospitalId) {
        Optional<HospitalConfigureBO> hospitalConfigureBoOptional = hospitalConfigureBOList.stream().filter(x -> x.getHospitalId().equals(hospitalId)).findFirst();
        return hospitalConfigureBoOptional.orElse(null);
    }
}
