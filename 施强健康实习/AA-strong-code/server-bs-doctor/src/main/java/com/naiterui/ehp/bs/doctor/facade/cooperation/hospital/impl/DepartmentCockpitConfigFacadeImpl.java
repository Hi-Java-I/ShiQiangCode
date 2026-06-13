package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.util.IdUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.HospitalConfigBaseDTO;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.DepartmentCockpitConfigFacade;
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
 * Time: 14:40
 *
 * @author Administrator
 */
@Service
@Slf4j
public class DepartmentCockpitConfigFacadeImpl extends BaseDataConfigHandler implements DepartmentCockpitConfigFacade {

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    private CooperationHospitalCockpitsShowConfigService cooperationHospitalCockpitsShowConfigService;

    @Resource
    private CooperationCommonConfigFacade cooperationConfigFacade;

    @Override
    public List<DepartmentCockpitConfigInfoVO> getHospitalDepartmentList(Long ucUserId, String departmentName) {
        List<CooperationHospitalConfigDO> configDOList = getConfigHospitalDOList(ucUserId, ConfigTypeEnum.TYPE_DEPARTMENT);
        if (CollectionUtils.isEmpty(configDOList)) {
            return Collections.emptyList();
        }

        //根据医院id进行分组
        Map<Long, List<CooperationHospitalConfigDO>> hospitalMap = configDOList.stream().collect(Collectors.groupingBy(CooperationHospitalConfigDO::getHospitalId));

        //获取医院配置列表
        List<Long> hospitalIdList = configDOList.stream().map(CooperationHospitalConfigDO::getHospitalId).collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(hospitalIdList, ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }

        //获取合作医院科室配置
        List<CooperationHospitalConfigureDO> departmentConfigureDoList = cooperationHospitalConfigureService.getHospitalAndConfigureList(hospitalIdList, ConfigTypeEnum.TYPE_DEPARTMENT.getCode());
        if (CollectionUtils.isEmpty(departmentConfigureDoList)) {
            return Collections.emptyList();
        }

        //如果关键字搜索不到数据，直接返回
        List<DepartmentConfigureBO> departmentConfigureBOList = departmentConfigureDoList.stream().map(
                cooperationHospitalConfigureDO -> {
                    DepartmentConfigureBO departmentConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class);
                    //特殊处理，原来对象中的医院id是真实的医院id，不能直接使用
                    departmentConfigureBO.setHospitalId(cooperationHospitalConfigureDO.getHospitalId());
                    return departmentConfigureBO;
                }
        ).collect(Collectors.toList());

        if (StringUtils.isNotEmpty(departmentName)) {
            departmentConfigureBOList = departmentConfigureBOList.stream().filter(x -> x.getName().contains(departmentName.trim()) || departmentName.trim().contains(x.getName())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(departmentConfigureBOList)) {
                return Collections.emptyList();
            }
        }

        //1、获取合作科室列表配置数据
        List<Long> configIdList = configDOList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());

        //2、获取对应的已配置的驾驶舱数据
        List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList = cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(configIdList, null, null);

        //此处不能只根据部门id分组，因为部门id是虚拟的并不唯一，并且不同的医院下的部门id可能是相同的。
        //Map<Long, List<CooperationHospitalCockpitsShowConfigDO>> departmentConfigMap = cooperationConfigFacade.getCockpitsShowConfigMapByDepartmentId(showConfigDOList);

        //3、查询医院下属的医生列表
        List<CooperationHospitalDoctorInfoDO> doctorInfoDOList = getCooperationHospitalDoctorList(hospitalIdList);
        //过滤掉没有医生的医院配置列表
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequestList = getDoctorBaseInfoRequestList(doctorInfoDOList);
        if (CollectionUtils.isNotEmpty(doctorBaseInfoRequestList)) {
            List<Long> existDoctorHospitalIdList = doctorBaseInfoRequestList.stream().map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getHospitalId).distinct().collect(Collectors.toList());
            hospitalConfigureBOList = hospitalConfigureBOList.stream().filter(x -> existDoctorHospitalIdList.contains(x.getHospitalId())).collect(Collectors.toList());
            log.info("查询存在医生的hospitalConfigureBOList医院列表:{}", JsonUtils.toJSONString(hospitalConfigureBOList));
        }

        HospitalConfigBaseDTO hospitalConfigBaseDTO = HospitalConfigBaseDTO.builder()
                .configDOList(configDOList)
                .doctorInfoVOList(doctorBaseInfoRequestList)
                .departmentConfigureDoList(departmentConfigureDoList)
                .departmentConfigureBOList(departmentConfigureBOList)
                .build();

        return hospitalConfigureBOList.stream().map(hospitalConfigureBO -> {
            DepartmentCockpitConfigInfoVO departmentDataConfigInfoVO = new DepartmentCockpitConfigInfoVO();
            //1、医院所属信息赋值
            departmentDataConfigInfoVO.setHospitalId(hospitalConfigureBO.getHospitalId());
            departmentDataConfigInfoVO.setHospitalName(hospitalConfigureBO.getHospitalName());
            departmentDataConfigInfoVO.setSerialNo(IdUtil.simpleUUID());

            //2、获取医院下属的科室信息、医生信息
            departmentDataConfigInfoVO.setDepartmentConfigList(getDepartmentInfoList(hospitalConfigureBO.getHospitalId(), departmentName, showConfigDOList, hospitalMap, hospitalConfigBaseDTO));
            return departmentDataConfigInfoVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取合作医院的配置列表
     *
     * @param hospitalId            医院id
     * @param searchDepartmentName  部门名称
     * @param hospitalConfigBaseDTO 封装对象
     * @return List<HospitalConfigInfoVO>
     */
    private List<DepartmentSimpleInfoVO> getDepartmentInfoList(Long hospitalId, String searchDepartmentName, List<CooperationHospitalCockpitsShowConfigDO> departmentShowConfigList, Map<Long, List<CooperationHospitalConfigDO>> hospitalMap, HospitalConfigBaseDTO hospitalConfigBaseDTO) {
        List<DepartmentConfigureBO> departmentConfigureBOList = hospitalConfigBaseDTO.getDepartmentConfigureBOList().stream().filter(x -> x.getHospitalId().equals(hospitalId)).collect(Collectors.toList());
        if (StringUtils.isNotEmpty(searchDepartmentName)) {
            //判断是否存在搜索的部门科室信息
            departmentConfigureBOList = departmentConfigureBOList.stream().filter(x -> x.getName().contains(searchDepartmentName.trim()) || searchDepartmentName.trim().contains(x.getName())).collect(Collectors.toList());
        }

        List<DepartmentSimpleInfoVO> departmentSimpleInfoList = new ArrayList<>();

        departmentConfigureBOList.forEach(departmentConfigureBO -> {
            //获取科室信息
            DepartmentSimpleInfoVO departmentConfigInfoVO = new DepartmentSimpleInfoVO();
            departmentConfigInfoVO.setDepartmentId(departmentConfigureBO.getId());
            departmentConfigInfoVO.setDepartmentName(departmentConfigureBO.getName());
            departmentConfigInfoVO.setSerialNo(IdUtil.simpleUUID());

            if (Objects.nonNull(hospitalMap)) {
                //获取当前的科室合作配置id
                Optional<CooperationHospitalConfigDO> hospitalConfigDoOptional = hospitalMap.get(departmentConfigureBO.getHospitalId()).stream().findFirst();
                hospitalConfigDoOptional.ifPresent(cooperationHospitalConfigDO -> departmentConfigInfoVO.setConfigId(cooperationHospitalConfigDO.getId()));
            }

            //科室驾驶舱配置赋值
            departmentConfigInfoVO.setNoSelectedDoctorIdList(new ArrayList<>());
            if (CollectionUtils.isNotEmpty(departmentShowConfigList)) {
                setDepartmentCockpitsConfigValue(departmentConfigInfoVO, departmentShowConfigList);
            }

            //获取该医院下属的医生信息
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> hospitalDoctorInfoList = hospitalConfigBaseDTO.getDoctorInfoVOList().stream().filter(x -> x.getHospitalId().equals(hospitalId)).collect(Collectors.toList());
            List<DoctorSimpleInfoVO> doctorSimpleInfoVOList = getDoctorSimpleInfoList(departmentConfigInfoVO.getConfigId(), departmentConfigureBO.getId(), hospitalDoctorInfoList);
            if (CollectionUtils.isNotEmpty(doctorSimpleInfoVOList)) {
                departmentConfigInfoVO.setDoctorConfigList(doctorSimpleInfoVOList);
                departmentSimpleInfoList.add(departmentConfigInfoVO);
            }
        });
        return departmentSimpleInfoList;
    }

    /**
     * 部门驾驶舱配置赋值
     *
     * @param departmentConfigInfoVO 科室配置信息
     * @param showConfigDOList 驾驶舱信息赋值
     */
    private void setDepartmentCockpitsConfigValue(DepartmentSimpleInfoVO departmentConfigInfoVO, List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList) {
        if (CollectionUtils.isEmpty(showConfigDOList)) {
            return;
        }

        //根据合作医院配置id和科室id2个条件，匹配是否存在已配置过的驾驶舱数据，避免只根据科室id获取多条数据的情况
        Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigOptional = showConfigDOList.stream().filter(x -> x.getConfigId().equals(departmentConfigInfoVO.getConfigId()) && departmentConfigInfoVO.getDepartmentId().equals(x.getDepartmentId())).findFirst();
        if (!cockpitsShowConfigOptional.isPresent()) {
            return;
        }

        CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = cockpitsShowConfigOptional.get();
        if (Objects.nonNull(cockpitsShowConfigDO.getCooperationDate())) {
            departmentConfigInfoVO.setCooperationDate(DateTimeFormatUtil.getLocalDateString(cockpitsShowConfigDO.getCooperationDate(), DateTimeFormatUtil.YYYY_MM_DD));
        }

        //同一个configId对应多条部门记录
        List<Long> noSelectedDoctorIdList = getDoctorIdList(showConfigDOList, ChooseStatusEnum.NO);
        List<Long> selectedDoctorIdList = getDoctorIdList(showConfigDOList, ChooseStatusEnum.YES);

        if(CollectionUtils.isNotEmpty(selectedDoctorIdList)){
            noSelectedDoctorIdList = noSelectedDoctorIdList.stream().filter(x->!selectedDoctorIdList.contains(x)).collect(Collectors.toList());
        }

        //配置未选择的医生信息
        departmentConfigInfoVO.setNoSelectedDoctorIdList(noSelectedDoctorIdList);
    }

    /**
     * 查询对应的医生列表
     *
     * @param departmentId           部门id
     * @param hospitalDoctorInfoList 统一封装对象
     * @return List<DoctorConfigInfoVO>
     */
    private List<DoctorSimpleInfoVO> getDoctorSimpleInfoList(Long configId, Long departmentId, List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> hospitalDoctorInfoList) {
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorInfoVOList = hospitalDoctorInfoList.stream().filter(x -> x.getDepartmentId().equals(departmentId)).collect(Collectors.toList());
        return doctorInfoVOList.stream().map(doctorInfoVO -> {
            DoctorSimpleInfoVO doctorSimpleInfoVO = new DoctorSimpleInfoVO();
            doctorSimpleInfoVO.setDoctorId(doctorInfoVO.getDoctorId());
            doctorSimpleInfoVO.setDoctorName(doctorInfoVO.getDoctorName());
            doctorSimpleInfoVO.setPhone(doctorInfoVO.getPhone());
            doctorSimpleInfoVO.setSerialNo(IdUtil.simpleUUID());
            doctorSimpleInfoVO.setDepartmentId(departmentId);
            doctorSimpleInfoVO.setConfigId(configId);
            return doctorSimpleInfoVO;
        }).collect(Collectors.toList());

    }
}
