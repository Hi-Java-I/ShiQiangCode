package com.naiterui.ehp.bs.doctor.handler;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.*;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.UseStatusEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.StrongErpFeignClientFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDataConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 16:12
 *
 * @author Administrator
 */
@Component
public class BaseDataConfigHandler {

    @Resource
    private CooperationHospitalDataConfigService cooperationHospitalDataConfigService;

    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    private CooperationHospitalDoctorInfoService cooperationHospitalDoctorInfoService;

    @Resource
    private StrongErpFeignClientFacade strongErpFeignClientFacade;

    /**
     * 获取数据配置id列表
     *
     * @param useType 使用类型
     * @return List<Long>
     */
    public List<Long> getDataConfigIdList(Integer useType, ConfigTypeEnum configTypeEnum) {
        List<CooperationHospitalDataConfigDO> cooperationHospitalDataConfigDOList = getDepartmentDataConfigList(useType, configTypeEnum);
        if (CollectionUtils.isEmpty(cooperationHospitalDataConfigDOList)) {
            return Collections.emptyList();
        }
        return cooperationHospitalDataConfigDOList.stream().map(CooperationHospitalDataConfigDO::getConfigId).collect(Collectors.toList());
    }

    /**
     * 获取某一种合作模式下配置的状态
     *
     * @param useType        开启状态
     * @param configTypeEnum 配置类型
     * @return List<CooperationHospitalDataConfigDO>
     */
    public List<CooperationHospitalDataConfigDO> getDepartmentDataConfigList(Integer useType, ConfigTypeEnum configTypeEnum) {
        return cooperationHospitalDataConfigService.getCooperationHospitalDataConfigList(useType, configTypeEnum.getCode());
    }

    /**
     * 获取未启用数据配置的合作医院类别
     *
     * @param configDOList 配置列表对象
     * @return List<CooperationHospitalConfigDO>
     */
    public List<CooperationHospitalConfigDO> getNoUseDataConfigList(List<CooperationHospitalConfigDO> configDOList, ConfigTypeEnum configTypeEnum) {
        List<Long> openConfigIdList = getDataConfigIdList(UseStatusEnum.OPEN.getCode(), configTypeEnum);
        if (CollectionUtils.isNotEmpty(openConfigIdList)) {
            //已配置的Id集合
            List<Long> configIdList = configDOList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());
            //排除掉启用的配置id集合
            List<Long> finalConfigIdList = configIdList.stream().filter(x -> !openConfigIdList.contains(x)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(finalConfigIdList)) {
                configDOList = configDOList.stream().filter(x -> finalConfigIdList.contains(x.getId())).collect(Collectors.toList());
            } else {
                return Collections.emptyList();
            }
        }
        return configDOList;
    }

    /**
     * 获取已启用的配置列表
     *
     * @param configDOList 配置列表
     * @return List<CooperationHospitalConfigDO>
     */
    public List<CooperationHospitalConfigDO> getUseDataConfigList(List<CooperationHospitalConfigDO> configDOList, ConfigTypeEnum configTypeEnum) {
        List<Long> openConfigIdList = getDataConfigIdList(UseStatusEnum.OPEN.getCode(), configTypeEnum);
        if (CollectionUtils.isEmpty(openConfigIdList)) {
            return Collections.emptyList();
        }

        List<Long> configIdList = configDOList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());
        List<Long> newConfigIdList = new ArrayList<>();
        configIdList.forEach(configId -> {
            if (openConfigIdList.contains(configId)) {
                newConfigIdList.add(configId);
            }
        });

        if (CollectionUtils.isEmpty(newConfigIdList)) {
            return Collections.emptyList();
        }
        return configDOList.stream().filter(x -> newConfigIdList.contains(x.getId())).collect(Collectors.toList());
    }


    /**
     * 获取部门配置列表
     *
     * @param departmentConfigureDoList 部门配置列表
     * @return List<DepartmentConfigureBO>
     */
    public List<DepartmentConfigureBO> getDepartmentConfigureBOList(List<CooperationHospitalConfigureDO> departmentConfigureDoList) {
        return departmentConfigureDoList.stream().map(cooperationHospitalConfigureDO -> {
            DepartmentConfigureBO departmentConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class);
            //特殊处理，原来表中存储的医院id为真实的医院id，但是在数据配置以及驾驶舱配置迭代中，需要使用假的医院id,避免查询数据错误
            departmentConfigureBO.setHospitalId(cooperationHospitalConfigureDO.getHospitalId());
            return departmentConfigureBO;
        }).collect(Collectors.toList());
    }

    /**
     * 查询合作配置类型
     *
     * @param configDOList   配置列表
     * @param configTypeEnum 合作类型
     * @return List<CooperationHospitalConfigureDO>
     */
    public List<CooperationHospitalConfigureDO> getDepartmentConfigureDoList(List<CooperationHospitalConfigDO> configDOList, ConfigTypeEnum configTypeEnum) {
        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        return cooperationHospitalConfigureService.getHospitalAndConfigureList(hospitalIdList, configTypeEnum.getCode());
    }

    /**
     * 获取勾选的医生Id集合
     *
     * @param showConfigDOList 驾驶舱配置列表
     * @param chooseStatusEnum 选择的枚举对象
     * @return List<Long>
     */
    public List<Long> getDoctorIdList(List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList, ChooseStatusEnum chooseStatusEnum) {
        List<Long> doctorIdList = new ArrayList<>();
        showConfigDOList.stream().filter(x -> x.getHasCooperation().equals(chooseStatusEnum.getCode())).forEach(showConfigDO -> {
            if (StringUtils.isNotEmpty(showConfigDO.getDoctorIds())) {
                doctorIdList.addAll(Arrays.stream(showConfigDO.getDoctorIds().replace("[", "").replace("]", "").split(",")).map(Long::parseLong).collect(Collectors.toList()));
            }
        });
        return doctorIdList;
    }


    /**
     * 根据
     *
     * @param ucUserId 当前的乐桃用户id
     * @return List<CooperationHospitalConfigDO>
     */
    public List<CooperationHospitalConfigDO> getConfigHospitalDOList(Long ucUserId, ConfigTypeEnum configTypeEnum) {
        //判断是否为特殊权限的人员
        Boolean hasPermission = strongErpFeignClientFacade.checkHasSpecialPermission(ucUserId);
        if (Boolean.TRUE.equals(hasPermission)) {
            return cooperationHospitalConfigService.getHospitalConfigListByDepartment(null, configTypeEnum.getCode());
        } else {
            //判断当前人员的行政管辖权限
            List<DepartmentVo> departmentVoList = strongErpFeignClientFacade.getDepartmentVoList(ucUserId);
            if (CollectionUtils.isEmpty(departmentVoList)) {
                return Collections.emptyList();
            }

            List<Long> departmentIdList = departmentVoList.stream().map(Department::getId).collect(Collectors.toList());
            return cooperationHospitalConfigService.getHospitalConfigListByDepartment(departmentIdList, configTypeEnum.getCode());
        }
    }

    /**
     * 根据医院id集合查询对应的医院或者科室信息配置
     *
     * @param hospitalIdList     医院id集合
     * @param searchHospitalName 医院名称
     * @param configTypeEnum     合作类型
     * @return List<HospitalConfigureBO>
     */
    public List<HospitalConfigureBO> getHospitalConfigureBOList(List<Long> hospitalIdList, String searchHospitalName, ConfigTypeEnum configTypeEnum) {
        if (CollectionUtils.isEmpty(hospitalIdList)) {
            return Collections.emptyList();
        }

        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(hospitalIdList, configTypeEnum.getCode());
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }

        if (StringUtils.isNotEmpty(searchHospitalName)) {
            searchHospitalName = searchHospitalName.trim();
            String finalSearchHospitalName = searchHospitalName;
            hospitalConfigureBOList = hospitalConfigureBOList.stream().filter(x -> x.getHospitalName().contains(finalSearchHospitalName) || finalSearchHospitalName.contains(x.getHospitalName())).collect(Collectors.toList());
        }
        return hospitalConfigureBOList;
    }

    /**
     * 获取合作医生列表
     *
     * @param hospitalIdList 医院id集合
     * @return List<CooperationHospitalDoctorInfoDO>
     */
    public List<CooperationHospitalDoctorInfoDO> getCooperationHospitalDoctorList(List<Long> hospitalIdList) {
        return cooperationHospitalDoctorInfoService.findByHospitalIds(new HashSet<>(hospitalIdList));
    }

    /**
     * 特殊处理，仅仅数据配置+驾驶舱配置迭代中使用
     * @param doctorInfoDOList 医院医生列表
     * @return List<SaveConfigureInfoRequest.DoctorBaseInfoRequest>
     */
    public List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> getDoctorBaseInfoRequestList(List<CooperationHospitalDoctorInfoDO> doctorInfoDOList) {
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequestList = new ArrayList<>();
        for (CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO : doctorInfoDOList) {
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> tempDoctorBaseInfoList = JsonUtils.parseList(cooperationHospitalDoctorInfoDO.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
            //特别注意，该对象中存储的是真实的医院id，不能通过合作医院配置主表中的医院id进行匹配，否则会丢失数据
            tempDoctorBaseInfoList.forEach(x -> x.setHospitalId(cooperationHospitalDoctorInfoDO.getHospitalId()));
            doctorBaseInfoRequestList.addAll(tempDoctorBaseInfoList);
        }
        return doctorBaseInfoRequestList;
    }

}
