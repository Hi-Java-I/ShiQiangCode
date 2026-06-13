package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CooperateConfigBaseRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CooperateConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SelectDoctorConfigRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalCockpitsShowConfigService;
import com.naiterui.ehp.bs.doctor.utils.DateTimeFormatUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 10:11
 *
 * @author Administrator
 */
@Component
@Slf4j
public class CooperationHospitalCockpitsShowConfigFacade {

    @Resource
    private CooperationHospitalCockpitsShowConfigService cooperationHospitalCockpitsShowConfigService;

    @Transactional(rollbackFor = Exception.class)
    public void saveCockpitsConfig(Long ucUserId, CooperateConfigBaseRequest cooperateConfigBaseRequest) {
        Asserts.notNull(cooperateConfigBaseRequest, ResultStatus.PARAM_ERROR.getMessage());
        log.info("合作医院配置保存的参数:{}", JsonUtils.toJSONString(cooperateConfigBaseRequest));

        //删除数据库里已存在的记录
        List<Long> configIdList = getAllConfigIdList(cooperateConfigBaseRequest.getDoctorConfigRequestList(), cooperateConfigBaseRequest.getDoctorSelectList());
        List<Long> departmentIdList = getAllDepartmentIdList(cooperateConfigBaseRequest.getDoctorConfigRequestList(), cooperateConfigBaseRequest.getDoctorSelectList());
        cooperationHospitalCockpitsShowConfigService.deleteCooperationHospitalCockpits(configIdList, departmentIdList, cooperateConfigBaseRequest.getConfigType());

        //更新不显示驾驶室的数据
        updateNoCooperateConfigData(ucUserId, cooperateConfigBaseRequest.getDoctorConfigRequestList(), cooperateConfigBaseRequest.getConfigType());

        //更新显示驾驶舱的的数据
        updateCooperateConfigData(ucUserId, cooperateConfigBaseRequest.getDoctorSelectList(), cooperateConfigBaseRequest.getConfigType());
    }

    public List<Long> getNoCooperateDepartmentIdList(List<CooperateConfigRequest> cooperateConfigRequestList){
        return cooperateConfigRequestList.stream().filter(x->Objects.nonNull(x.getDepartmentId()) && x.getDepartmentId() > 0).map(CooperateConfigRequest::getDepartmentId).distinct().collect(Collectors.toList());
    }

    public List<Long> getNoCooperateConfigIdList(List<CooperateConfigRequest> cooperateConfigRequestList){
        return cooperateConfigRequestList.stream().map(CooperateConfigRequest::getConfigId).filter(configId -> Objects.nonNull(configId)).distinct().collect(Collectors.toList());
    }

    public List<Long> getConfigIdList(List<SelectDoctorConfigRequest> doctorSelectList){
       return doctorSelectList.stream().filter(x-> Objects.nonNull(x.getConfigId()) && x.getConfigId() > 0).map(SelectDoctorConfigRequest::getConfigId).distinct().collect(Collectors.toList());
    }

    public List<Long> getDepartmentIdList(List<SelectDoctorConfigRequest> doctorSelectList){
        return doctorSelectList.stream().filter(x-> Objects.nonNull(x.getDepartmentId()) && x.getDepartmentId()> 0).map(SelectDoctorConfigRequest::getDepartmentId).distinct().collect(Collectors.toList());
    }

    public List<Long> getAllDepartmentIdList(List<CooperateConfigRequest> cooperateConfigRequestList, List<SelectDoctorConfigRequest> doctorSelectList){
        List<Long> departmentIdList1 = getNoCooperateDepartmentIdList(cooperateConfigRequestList);
        List<Long> departmentIdList2 = getDepartmentIdList(doctorSelectList);
        if(CollectionUtils.isNotEmpty(departmentIdList2)) {
            departmentIdList1.addAll(departmentIdList2);
        }
        return departmentIdList1;
    }

    public List<Long> getAllConfigIdList(List<CooperateConfigRequest> cooperateConfigRequestList, List<SelectDoctorConfigRequest> doctorSelectList){
        List<Long> configIdList1 = getNoCooperateConfigIdList(cooperateConfigRequestList);
        List<Long> configIdList2 = getConfigIdList(doctorSelectList);
        if(CollectionUtils.isNotEmpty(configIdList2)) {
            configIdList1.addAll(configIdList2);
        }
        return configIdList1;
    }

    /**
     * 保存不显示驾驶舱的医生等信息
     * @param ucUserId 当前登录人id
     * @param cooperateConfigRequestList 选择的医生列表
     * @param configType 合作类型
     */
    public void updateNoCooperateConfigData(Long ucUserId, List<CooperateConfigRequest> cooperateConfigRequestList, Integer configType){
        if(CollectionUtils.isEmpty(cooperateConfigRequestList)){
            return;
        }

        //根据条件查询配置信息
        List<Long> configIdList = getNoCooperateConfigIdList(cooperateConfigRequestList);
        List<Long> departmentIdList = getNoCooperateDepartmentIdList(cooperateConfigRequestList);
        List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDoList = cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(configIdList, departmentIdList, ChooseStatusEnum.NO.getCode());

        List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigNewList = new ArrayList<>();
        cooperateConfigRequestList.forEach(cooperateConfigRequest -> cockpitsShowConfigNewList.add(getCockpitsShowConfigDO(ucUserId,cooperateConfigRequest, cockpitsShowConfigDoList, configType)));
        cooperationHospitalCockpitsShowConfigService.saveOrUpdateBatch(cockpitsShowConfigNewList);
    }

    /**
     * 保存已选择的合作医院数据
     * @param ucUserId 当前登录人id
     * @param doctorSelectList 选择的医生列表
     */
    public void updateCooperateConfigData(Long ucUserId, List<SelectDoctorConfigRequest> doctorSelectList, Integer configType){
        if(CollectionUtils.isEmpty(doctorSelectList)){
            return;
        }

        List<Long> configIdList = doctorSelectList.stream().filter(x-> Objects.nonNull(x.getConfigId()) && x.getConfigId() > 0).map(SelectDoctorConfigRequest::getConfigId).collect(Collectors.toList());
        List<Long> departmentIdList = doctorSelectList.stream().filter(x->Objects.nonNull(x.getDepartmentId()) && x.getDepartmentId() > 0).map(SelectDoctorConfigRequest::getDepartmentId).collect(Collectors.toList());
        List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDoList = cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(configIdList, departmentIdList, ChooseStatusEnum.YES.getCode());

        List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigNewList = new ArrayList<>();
        doctorSelectList.forEach(selectDoctorConfigRequest -> {
            CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = new CooperationHospitalCockpitsShowConfigDO();

            Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigOptional = getCooperationHospitalCockpitsShowConfigDO(cockpitsShowConfigDoList, selectDoctorConfigRequest.getConfigId(), selectDoctorConfigRequest.getDepartmentId(), ChooseStatusEnum.YES);
            if (cockpitsShowConfigOptional.isPresent()) {
                cockpitsShowConfigDO = cockpitsShowConfigOptional.get();
            }

            if(CollectionUtils.isNotEmpty(selectDoctorConfigRequest.getSelectedDoctorIdList())) {
                cockpitsShowConfigDO.setDoctorIds("["+StringUtils.join(selectDoctorConfigRequest.getSelectedDoctorIdList(), ",")+"]");
            }

            cockpitsShowConfigDO.setCooperationDate(null);
            if (StringUtils.isNotEmpty(selectDoctorConfigRequest.getCooperationDate())) {
                cockpitsShowConfigDO.setCooperationDate(DateTimeFormatUtil.getLocalDate(selectDoctorConfigRequest.getCooperationDate(), DateTimeFormatUtil.YYYY_MM_DD));
            }
            cockpitsShowConfigDO.setHasCooperation(ChooseStatusEnum.YES.getCode());
            cockpitsShowConfigDO.setConfigType(configType);
            cockpitsShowConfigDO.setDelFlag(DelFlagEnum.NO.getValue());
            cockpitsShowConfigDO.setDepartmentId(selectDoctorConfigRequest.getDepartmentId());
            cockpitsShowConfigDO.setConfigId(selectDoctorConfigRequest.getConfigId());
            cockpitsShowConfigDO.setChangedBy(ucUserId);
            cockpitsShowConfigNewList.add(cockpitsShowConfigDO);
        });
        cooperationHospitalCockpitsShowConfigService.saveOrUpdateBatch(cockpitsShowConfigNewList);
    }

    /**
     *
     * @param cockpitsShowConfigDoList 驾驶舱配置列表
     * @param configId 配置id
     * @param departmentId 部门id
     * @return Optional<CooperationHospitalCockpitsShowConfigDO>
     */
    private Optional<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigDO(List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDoList, Long configId, Long departmentId, ChooseStatusEnum chooseStatusEnum){
        Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigOptional;
        if(Objects.nonNull(departmentId) && departmentId > 0){
            //科室合作
            cockpitsShowConfigOptional = cockpitsShowConfigDoList.stream().filter(x -> x.getConfigId().equals(configId)  && x.getDepartmentId().equals(departmentId) && chooseStatusEnum.getCode().equals(x.getHasCooperation())).findFirst();
        }else{
            //医院合作、医生合作
            cockpitsShowConfigOptional = cockpitsShowConfigDoList.stream().filter(x -> x.getConfigId().equals(configId) && chooseStatusEnum.getCode().equals(x.getHasCooperation())).findFirst();
        }
        return cockpitsShowConfigOptional;
    }

    /**
     *
     * @param cooperateConfigRequest 合作医院请求对象
     * @param cockpitsShowConfigDoList 配置列表
     * @return CooperationHospitalCockpitsShowConfigDOc
     */
    private CooperationHospitalCockpitsShowConfigDO getCockpitsShowConfigDO(Long ucUserId, CooperateConfigRequest cooperateConfigRequest, List<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigDoList, Integer configType) {
        CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = new CooperationHospitalCockpitsShowConfigDO();
        cockpitsShowConfigDO.setChangedBy(ucUserId);

        if (CollectionUtils.isNotEmpty(cockpitsShowConfigDoList)) {
            Optional<CooperationHospitalCockpitsShowConfigDO> cockpitsShowConfigOptional = getCooperationHospitalCockpitsShowConfigDO(cockpitsShowConfigDoList, cooperateConfigRequest.getConfigId(), cooperateConfigRequest.getDepartmentId(), ChooseStatusEnum.NO);
            if (cockpitsShowConfigOptional.isPresent()) {
                cockpitsShowConfigDO = cockpitsShowConfigOptional.get();
            }
        }

        cockpitsShowConfigDO.setConfigType(configType);
        cockpitsShowConfigDO.setDelFlag(DelFlagEnum.NO.getValue());
        cockpitsShowConfigDO.setDepartmentId(cooperateConfigRequest.getDepartmentId());
        cockpitsShowConfigDO.setConfigId(cooperateConfigRequest.getConfigId());
        cockpitsShowConfigDO.setChangedBy(ucUserId);
        cockpitsShowConfigDO.setHasCooperation(ChooseStatusEnum.NO.getCode());
        if(CollectionUtils.isNotEmpty(cooperateConfigRequest.getNoSelectedDoctorIdList())) {
            cockpitsShowConfigDO.setDoctorIds("["+StringUtils.join(cooperateConfigRequest.getNoSelectedDoctorIdList(), ",")+"]");
        }

        cockpitsShowConfigDO.setCooperationDate(null);
        if (StringUtils.isNotEmpty(cooperateConfigRequest.getCooperationDate())) {
            cockpitsShowConfigDO.setCooperationDate(DateTimeFormatUtil.getLocalDate(cooperateConfigRequest.getCooperationDate(), DateTimeFormatUtil.YYYY_MM_DD));
        }
        return cockpitsShowConfigDO;
    }
}
