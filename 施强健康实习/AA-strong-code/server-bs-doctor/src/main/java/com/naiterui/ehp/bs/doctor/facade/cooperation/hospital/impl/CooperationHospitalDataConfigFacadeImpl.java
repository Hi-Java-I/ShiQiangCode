package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalDataConfigVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDataConfigDO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.DictConfigDTO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.UseStatusEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDataConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigDetailRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigUseStateRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDataConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 17:25
 *
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationHospitalDataConfigFacadeImpl extends BaseDataConfigHandler implements CooperationHospitalDataConfigFacade {

    @Resource
    private CooperationHospitalDataConfigService cooperationHospitalDataConfigService;

    @Resource
    private CooperationCommonConfigFacade cooperationCommonConfigFacade;

    @Override
    public List<HospitalDataConfigVO> getHospitalInfoList(Long ucUserId, String searchHospitalName) {
        //获取合作医院的用户权限配置
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //过滤掉已启用数据配置的数据
        return getHospitalDataConfigVOList(getNoUseDataConfigList(configDOList, ConfigTypeEnum.TYPE_HOSPITAL), searchHospitalName);
    }

    @Override
    public List<HospitalDataConfigVO> getHospitalOpenRecordList(Long ucUserId, String searchHospitalName) {
        //获取合作医院的用户权限配置
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //查询已启用的数据配置的医院
        List<Long> openConfigIdList = getDataConfigIdList(UseStatusEnum.OPEN.getCode(), ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(openConfigIdList)) {
            return Collections.emptyList();
        }

        //只查询已启用的配置
        configDOList = getUseDataConfigList(configDOList, ConfigTypeEnum.TYPE_HOSPITAL);
        return getHospitalDataConfigVOList(configDOList, searchHospitalName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateHospitalDataConfigUseState(DataConfigUseStateRequest dataConfigUseStateRequest, Long ucUserId,Integer useType) {
        AssertUtils.isTrue(CollectionUtils.isNotEmpty(dataConfigUseStateRequest.getDataConfigRequestList()), ResultStatus.PARAM_ERROR.getMessage());

        List<DataConfigRequest> dataConfigRequestList = dataConfigUseStateRequest.getDataConfigRequestList();
        List<Long> configIdList = CollectionUtils.convertList(dataConfigRequestList, DataConfigRequest::getConfigId);
        List<Long> departmentIdList = dataConfigRequestList.stream().filter(x -> Objects.nonNull(x.getDepartmentId()) && x.getDepartmentId() > 0).map(DataConfigRequest::getDepartmentId).collect(Collectors.toList());
        cooperationHospitalDataConfigService.updateHospitalDataConfig(configIdList, departmentIdList, ucUserId, useType, dataConfigUseStateRequest.getConfigType());
    }


    /**
     * 检查请求的参数对象
     *
     * @param dataConfigDetailRequest 数据配置请求对象
     * @param configType              合作模式
     */
    private void checkRequestParams(DataConfigDetailRequest dataConfigDetailRequest, Integer configType) {
        AssertUtils.isTrue(Objects.nonNull(dataConfigDetailRequest), ResultStatus.PARAM_ERROR.getMessage());
        AssertUtils.isTrue(Objects.nonNull(configType), "合作模式不能为空");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveHospitalDataConfig(Long ucUserId, DataConfigDetailRequest dataConfigDetailRequest, Integer configType) {
        //验证请求的参数
        checkRequestParams(dataConfigDetailRequest, configType);

        List<Long> configIdList = dataConfigDetailRequest.getConfigId();
        List<Long> departmentIdList = dataConfigDetailRequest.getDepartmentId();

        //查询已经配置过的配置列表
        List<CooperationHospitalDataConfigDO> cooperationHospitalDataConfigDOList = cooperationHospitalDataConfigService.getCooperationHospitalDataConfigList(configIdList, departmentIdList, configType);

        List<CooperationHospitalDataConfigDO> newDataConfigList = new ArrayList<>();
        boolean isExistDepartment = CollectionUtils.isNotEmpty(dataConfigDetailRequest.getDepartmentId()) && dataConfigDetailRequest.getConfigId().size() == dataConfigDetailRequest.getDepartmentId().size();

        for (int i = 0; i < dataConfigDetailRequest.getConfigId().size(); i++) {
            Long myConfigId = dataConfigDetailRequest.getConfigId().get(i);
            Long departmentId = isExistDepartment ? dataConfigDetailRequest.getDepartmentId().get(i) : 0L;

            CooperationHospitalDataConfigDO cooperationHospitalDataConfigDO = getCooperationHospitalDataConfigDO(cooperationHospitalDataConfigDOList, myConfigId, departmentId, configType);
            if (Objects.isNull(cooperationHospitalDataConfigDO)) {
                cooperationHospitalDataConfigDO = new CooperationHospitalDataConfigDO();
                cooperationHospitalDataConfigDO.setConfigId(myConfigId);
                cooperationHospitalDataConfigDO.setDepartmentId(departmentId);
                cooperationHospitalDataConfigDO.setCreatedBy(ucUserId);
                cooperationHospitalDataConfigDO.setDelFlag(DelFlagEnum.NO.getValue());
            }

            cooperationHospitalDataConfigDO.setConfigType(configType);
            cooperationHospitalDataConfigDO.setUseType(UseStatusEnum.OPEN.getCode());
            cooperationHospitalDataConfigDO.setChangedBy(ucUserId);
            cooperationHospitalDataConfigDO.setChangedAt(LocalDateTime.now());

            DictConfigDTO dictConfigDTO = new DictConfigDTO();
            BeanUtil.copyProperties(dataConfigDetailRequest, dictConfigDTO);

            dictConfigDTO.setCockpitsList(dataConfigDetailRequest.getCockpitsList());
            dictConfigDTO.setDictTypeConfigList(dataConfigDetailRequest.getDictTypeConfigList());
            cooperationHospitalDataConfigDO.setNormDataConfigJson(JsonUtils.toJSONString(dictConfigDTO));
            //封装json对象
            newDataConfigList.add(cooperationHospitalDataConfigDO);
        }

        if (CollectionUtils.isNotEmpty(newDataConfigList)) {
            cooperationHospitalDataConfigService.saveOrUpdateBatch(newDataConfigList);
        }
    }

    /**
     * 获取合作医院的配置对象
     *
     * @param cooperationHospitalDataConfigDOList 合作医院配置列表
     * @param myConfigId                          配置Id
     * @param departmentId                        部门Id
     * @return CooperationHospitalDataConfigDO
     */
    private CooperationHospitalDataConfigDO getCooperationHospitalDataConfigDO(List<CooperationHospitalDataConfigDO> cooperationHospitalDataConfigDOList, Long myConfigId, Long departmentId, Integer configType) {
        List<CooperationHospitalDataConfigDO> dataConfigList = cooperationHospitalDataConfigDOList.stream()
                .filter(x -> x.getConfigType().equals(configType) && x.getConfigId().equals(myConfigId))
                .collect(Collectors.toList());
        Optional<CooperationHospitalDataConfigDO> cooperationHospitalDataConfigOptional;
        if (Objects.nonNull(departmentId) && departmentId > 0) {
            cooperationHospitalDataConfigOptional = dataConfigList.stream().filter(x -> x.getDepartmentId().equals(departmentId)).findFirst();
        } else {
            cooperationHospitalDataConfigOptional = dataConfigList.stream().findFirst();
        }
        return cooperationHospitalDataConfigOptional.orElse(null);
    }


    /**
     * 返回符合条件的数据配置-合作医院列表
     *
     * @param configDOList       配置列表
     * @param searchHospitalName 搜索关键字
     * @return List<HospitalDataConfigVO>
     */
    private List<HospitalDataConfigVO> getHospitalDataConfigVOList(List<CooperationHospitalConfigDO> configDOList, String searchHospitalName) {
        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationCommonConfigFacade.getHospitalConfigureBOList(hospitalIdList, searchHospitalName, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }

        return hospitalConfigureBOList.stream().map(hospitalConfigureBO -> {
            HospitalDataConfigVO hospitalDataConfigVO = new HospitalDataConfigVO();
            BeanUtil.copyProperties(hospitalConfigureBO, hospitalDataConfigVO);

            List<CooperationHospitalConfigDO> tempConfigList = configDOList.stream().filter(x -> x.getHospitalId().equals(hospitalConfigureBO.getHospitalId())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(tempConfigList)) {
                Optional<CooperationHospitalConfigDO> hospitalConfigOptional = tempConfigList.stream().findFirst();
                hospitalConfigOptional.ifPresent(cooperationHospitalConfigDO -> hospitalDataConfigVO.setConfigId(cooperationHospitalConfigDO.getId()));
            }
            return hospitalDataConfigVO;
        }).collect(Collectors.toList());
    }
}
