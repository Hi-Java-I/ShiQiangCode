package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.util.IdUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentConfigInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorConfigInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.HospitalConfigBaseDTO;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.HospitalCockpitConfigFacade;
import com.naiterui.ehp.bs.doctor.handler.BaseDataConfigHandler;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalCockpitsShowConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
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
public class HospitalCockpitConfigFacadeImpl extends BaseDataConfigHandler implements HospitalCockpitConfigFacade {

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    private CooperationHospitalCockpitsShowConfigService cooperationHospitalCockpitsShowConfigService;

    @Resource
    private CooperationCommonConfigFacade cooperationConfigFacade;


    @Override
    public List<HospitalCockpitConfigInfoVO> getHospitalConfigVOList(Long ucUserId, String searchHospitalName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_HOSPITAL);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //根据医院id进行分组
        Map<Long, List<CooperationHospitalConfigDO>> hospitalMap = configDOList.stream().collect(Collectors.groupingBy(CooperationHospitalConfigDO::getHospitalId));

        List<Long> configIdList = configDOList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());
        Map<Long, List<CooperationHospitalCockpitsShowConfigDO>> cockpitsShowConfigDoMap = cooperationConfigFacade.getHospitalCockpitsShowConfig(cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(configIdList, null, null));

        //2、查询医院配置
        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(hospitalIdList, ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        if (StringUtils.isNotEmpty(searchHospitalName)) {
            hospitalConfigureBOList = hospitalConfigureBOList.stream().filter(x -> x.getHospitalName().contains(searchHospitalName.trim()) || searchHospitalName.trim().contains(x.getHospitalName())).collect(Collectors.toList());
        }

        //查询符合条件的医院配置列表
        log.info("符合条件的医院配置列表hospitalConfigureBOList:{}", JsonUtils.toJSONString(hospitalConfigureBOList));
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }


        //3、查询医院下属的医生列表x
        List<CooperationHospitalDoctorInfoDO> doctorInfoDOList = getCooperationHospitalDoctorList(hospitalIdList);
        log.info("符合条件的医院下属的医生列表doctorInfoDOList:{}", JsonUtils.toJSONString(doctorInfoDOList));

        if (CollectionUtils.isNotEmpty(doctorInfoDOList)) {
            //根据医生表中的医院id去过滤掉没有医生的医院
            List<Long> existHospitalIdList = doctorInfoDOList.stream().map(CooperationHospitalDoctorInfoDO::getHospitalId).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(existHospitalIdList)) {
                hospitalConfigureBOList = hospitalConfigureBOList.stream().filter(x -> existHospitalIdList.contains(x.getHospitalId())).collect(Collectors.toList());
            }
            log.info("过滤掉没有医生医院,hospitalConfigureBOList:{}", JsonUtils.toJSONString(hospitalConfigureBOList));
        }

        //获取查询医院对应的医生列表
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequestList = getDoctorBaseInfoRequestList(doctorInfoDOList);

        //获取合作医院科室配置
        List<CooperationHospitalConfigureDO> departmentConfigureDoList = cooperationHospitalConfigureService.getHospitalAndConfigureList(hospitalIdList, ConfigTypeEnum.TYPE_DEPARTMENT.getCode());

        HospitalConfigBaseDTO hospitalConfigBaseDTO = HospitalConfigBaseDTO.builder()
                .configDOList(configDOList)
                .doctorInfoVOList(doctorBaseInfoRequestList)
                .departmentConfigureDoList(departmentConfigureDoList)
                .build();

        return hospitalConfigureBOList.stream().map(hospitalConfigureBO -> {
            HospitalCockpitConfigInfoVO hospitalConfigInfoVO = new HospitalCockpitConfigInfoVO();
            hospitalConfigInfoVO.setHospitalId(hospitalConfigureBO.getHospitalId());
            hospitalConfigInfoVO.setHospitalName(hospitalConfigureBO.getHospitalName());
            hospitalConfigInfoVO.setSerialNo(IdUtil.simpleUUID());
            hospitalConfigInfoVO.setConfigId(cooperationConfigFacade.getConfigId(hospitalConfigureBO.getHospitalId(), hospitalMap.get(hospitalConfigureBO.getHospitalId())));

            //绑定驾驶舱配置的信息
            hospitalConfigInfoVO.setNoSelectedDoctorIdList(new ArrayList<>());
            if (Objects.nonNull(cockpitsShowConfigDoMap)) {
                setCockpitsConfigValue(hospitalConfigInfoVO, cockpitsShowConfigDoMap.get(hospitalConfigInfoVO.getConfigId()));
            }
            hospitalConfigInfoVO.setDepartmentConfigList(getHospitalConfigList(hospitalConfigInfoVO.getConfigId(), hospitalConfigureBO.getHospitalId(), hospitalConfigBaseDTO));
            return hospitalConfigInfoVO;
        }).collect(Collectors.toList());
    }



    /**
     * 对象赋值
     * @param hospitalConfigInfoVO 对象
     * @param showConfigDOList     驾驶舱配置列表
     */
    private void setCockpitsConfigValue(HospitalCockpitConfigInfoVO hospitalConfigInfoVO, List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList) {
        if (CollectionUtils.isEmpty(showConfigDOList)) {
            return;
        }

        //同一个configId对应多条部门记录
        List<Long> noSelectedDoctorIdList = getDoctorIdList(showConfigDOList, ChooseStatusEnum.NO);
        List<Long> selectedDoctorIdList = getDoctorIdList(showConfigDOList, ChooseStatusEnum.YES);

        if(CollectionUtils.isNotEmpty(selectedDoctorIdList)){
            noSelectedDoctorIdList = noSelectedDoctorIdList.stream().filter(x->!selectedDoctorIdList.contains(x)).collect(Collectors.toList());
        }

        //存在多条随机获取一条，并查询对应的合作日期
        Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigOptional = showConfigDOList.stream().filter(x -> x.getConfigId().equals(hospitalConfigInfoVO.getConfigId())).findFirst();
        if (!cockpitsShowConfigOptional.isPresent()) {
            return;
        }

        CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = cockpitsShowConfigOptional.get();
        if (Objects.nonNull(cockpitsShowConfigDO.getCooperationDate())) {
            hospitalConfigInfoVO.setCooperationDate(DateTimeFormatUtil.getLocalDateString(cockpitsShowConfigDO.getCooperationDate(), DateTimeFormatUtil.YYYY_MM_DD));
        }

        //配置未选择的医生信息
        hospitalConfigInfoVO.setNoSelectedDoctorIdList(noSelectedDoctorIdList);
    }


    /**
     * 获取合作医院的配置列表
     *
     * @param configId              配置主键id
     * @param hospitalId            医院id
     * @param hospitalConfigBaseDTO 封装对象
     * @return List<HospitalConfigInfoVO>
     */
    private List<DepartmentConfigInfoVO> getHospitalConfigList(Long configId, Long hospitalId, HospitalConfigBaseDTO hospitalConfigBaseDTO) {
        //获取科室列表
        List<CooperationHospitalConfigureDO> departmentList = hospitalConfigBaseDTO.getDepartmentConfigureDoList().stream().filter(x -> x.getHospitalId().equals(hospitalId)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(departmentList)) {
            return Collections.emptyList();
        }

        List<DepartmentConfigInfoVO> departmentConfigInfoVOList = new ArrayList<>();
        departmentList.forEach(cooperationHospitalConfigureDO -> {
            //获取下属的医生信息
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> hospitalDoctorInfoList = hospitalConfigBaseDTO.getDoctorInfoVOList().stream().filter(x -> x.getHospitalId().equals(hospitalId)).collect(Collectors.toList());
            List<DoctorConfigInfoVO> doctorConfigInfoVOList = getDoctorConfigVOList(configId, cooperationHospitalConfigureDO.getDepartmentId(), hospitalDoctorInfoList);
            if (CollectionUtils.isNotEmpty(doctorConfigInfoVOList)) {
                //封装部门信息
                DepartmentConfigInfoVO departmentConfigInfoVO = new DepartmentConfigInfoVO();
                departmentConfigInfoVO.setDepartmentId(cooperationHospitalConfigureDO.getDepartmentId());
                DepartmentConfigureBO departmentConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class);
                departmentConfigInfoVO.setDepartmentName(Objects.nonNull(departmentConfigureBO) ? departmentConfigureBO.getName() : StringUtils.EMPTY);
                departmentConfigInfoVO.setSerialNo(IdUtil.simpleUUID());
                departmentConfigInfoVO.setConfigId(configId);
                departmentConfigInfoVO.setDoctorConfigList(doctorConfigInfoVOList);
                departmentConfigInfoVOList.add(departmentConfigInfoVO);
            }
        });
        return departmentConfigInfoVOList;
    }

    /**
     * 查询对应的医生列表
     *
     * @param departmentId           部门id
     * @param hospitalDoctorInfoList 统一封装对象
     * @return List<DoctorConfigInfoVO>
     */
    private List<DoctorConfigInfoVO> getDoctorConfigVOList(Long configId, Long departmentId, List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> hospitalDoctorInfoList) {
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorInfoVOList = hospitalDoctorInfoList.stream()
                .filter(x -> x.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
        return doctorInfoVOList.stream().map(doctorInfoVO -> {
            DoctorConfigInfoVO doctorConfigInfoVO = new DoctorConfigInfoVO();
            doctorConfigInfoVO.setDoctorId(doctorInfoVO.getDoctorId());
            doctorConfigInfoVO.setDoctorName(doctorInfoVO.getDoctorName());
            doctorConfigInfoVO.setPhone(doctorInfoVO.getPhone());
            doctorConfigInfoVO.setSerialNo(IdUtil.simpleUUID());
            doctorConfigInfoVO.setConfigId(configId);
            doctorConfigInfoVO.setDepartmentId(departmentId);
            return doctorConfigInfoVO;
        }).collect(Collectors.toList());
    }
}
