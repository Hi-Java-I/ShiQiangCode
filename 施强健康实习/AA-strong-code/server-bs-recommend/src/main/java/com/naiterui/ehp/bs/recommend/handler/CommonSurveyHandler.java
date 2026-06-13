package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.medicationcycle.BuildDetailDTO;
import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.JoinGroupStatusEnum;
import com.drstrong.health.common.enums.MedicationCycleStatusEnum;
import com.drstrong.health.common.enums.PrecriptionOnlineTypeEnum;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import com.drstrong.health.user.vo.contract.UserItemActionProcessEventContent;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IMedicationCyclePlanService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.signSaveScaleSendRecord.PatientSignSaveScaleRecordEvent;
import com.naiterui.ehp.bs.recommend.service.eventTrace.signSaveScaleSendRecord.PatientSignSaveScaleRecordFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CommonSurveyHandler {


    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Value("#{'${build.phase.record.project.code.list:ACT_GNQ}'.split(',')}")
    private List<String> recordProjectCodeList;

    @Value("#{'${build.phase.record.project.sku.contain.list:XZ25021339998,XZ24102531627,XZ24013006332,XZ24012906313,M24051228018-1}'.split(',')}")
    private List<String> recordProjectSkuList;


    /**
     * 处理线上药品签收后逻辑  可先按医患ID分组后 分别处理
     * @param medicationCyclePlanReqs
     */
    public void handlePreSendAfterSignOnline(List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        log.info("线上签收处理:{}", JSON.toJSONString(medicationCyclePlanReqs));
        // 签收处理心身临观2,3阶段量表
        if (CollectionUtil.isEmpty(medicationCyclePlanReqs)) {
            return;
        }
        handPatientFollowPhase(medicationCyclePlanReqs, PrecriptionOnlineTypeEnum.ONLINE.getValue());
    }

    private void handPatientFollowPhase(List<MedicationCyclePlanReq> medicationCyclePlanReqs, Integer prescriptionOnline) {
        List<PatientGroupDTO> signPatientGroupDtos = new ArrayList<>();
        for (MedicationCyclePlanReq medicationCyclePlanReq : medicationCyclePlanReqs) {
            Long ucDoctorId = medicationCyclePlanReq.getUcDoctorId();
            Long ucPatientId = medicationCyclePlanReq.getUcPatientId();
            // 获取医患入组信息
            List<ActivityProjectPatientGroupSimpleVO> patientGroups = batchGetPatientGroup(Collections.singletonList(ucDoctorId), Collections.singletonList(ucPatientId));
            if (CollectionUtil.isEmpty(patientGroups)) {
                return;
            }
            // 组装入组
            List<PatientGroupDTO> patientGroupDtoList = getPatientGroupGroupDtos(ucDoctorId, ucPatientId, patientGroups, prescriptionOnline);
            // 筛选全部签收的医患临观组
            signPatientGroupDtos = getSignPatientGroupList(prescriptionOnline, ucDoctorId, ucPatientId, patientGroupDtoList);

        }
        // 预保存量表记录
        preSaveScaleRecord(signPatientGroupDtos);
    }

    private List<PatientGroupDTO> getSignPatientGroupList(Integer prescriptionOnline, Long ucDoctorId, Long ucPatientId, List<PatientGroupDTO> patientGroupDtoList) {
        List<PatientGroupDTO> patientGroupDtos = new ArrayList<>();
        if (CollectionUtil.isEmpty(patientGroupDtoList)) {
            return patientGroupDtos;
        }
        for (PatientGroupDTO patientGroupDto : patientGroupDtoList) {
            // 根据入组id查skuCode（线上）  skuName（线下）
            ActivityProjectPatientGroupDetailVO joinPatientGroupValue = ucUserFacadePlus.getJoinPatientGroupValue(patientGroupDto.getGroupId(), ucDoctorId, ucPatientId);
            if (Objects.isNull(joinPatientGroupValue)
                    || (CollectionUtil.isEmpty(joinPatientGroupValue.getMatchedItemList()))) {
                continue;
            }
            // 获取医生加入项目时间，项目结束时间
            DoctorJoinProjectInfoDTO doctorJoinProjectInfoDTO = getDoctorJoinProjectInfoDto(ucDoctorId, patientGroupDto.getProjectId());
            if (Objects.isNull(doctorJoinProjectInfoDTO) || Objects.isNull(doctorJoinProjectInfoDTO.getJoinTime()) || Objects.isNull(doctorJoinProjectInfoDTO.getProjectEndTime())) {
                continue;
            }
            // 医患skuCode（线上）  skuName（线下） 查生效的用药周期
            List<String> skuCodes = joinPatientGroupValue.getMatchedItemList().stream().map(UserItemActionProcessEventContent::getSkuCode).collect(Collectors.toList());
            List<String> skuNames = joinPatientGroupValue.getMatchedItemList().stream().map(UserItemActionProcessEventContent::getItemName).collect(Collectors.toList());
            List<MedicationCyclePlan> medicationCyclePlans = getMedicationCyclePlans(skuCodes, skuNames, patientGroupDto, prescriptionOnline, doctorJoinProjectInfoDTO);
            log.info("查询签收用药周期：{} skuCodes:{} skuNames:{}", medicationCyclePlans, skuCodes, skuNames);
            if (CollectionUtil.isEmpty(medicationCyclePlans)) {
                continue;
            }
            // 是否所有药品签收     --   判断生效的用药周期和入组的药品数量是否全部包含，包含即签收
            if (checkAllSignStatus(prescriptionOnline, skuCodes, skuNames, medicationCyclePlans,patientGroupDto.getProjectCode())) {
                continue;
            }
            // 获取用药开始时间
            patientGroupDto.setMedicationStartTime(getMedicationDate(medicationCyclePlans, prescriptionOnline));
            patientGroupDtos.add(patientGroupDto);
        }
        return patientGroupDtos;
    }

    private DoctorJoinProjectInfoDTO getDoctorJoinProjectInfoDto(Long ucDoctorId, Long projectId) {
        DoctorJoinRequest doctorJoinRequest = new DoctorJoinRequest();
        doctorJoinRequest.setProjectId(projectId);
        doctorJoinRequest.setUcUserId(ucDoctorId);
        doctorJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        return ucUserFacadePlus.queryDoctorJoinProjectInfo(doctorJoinRequest);
    }

    private void preSaveScaleRecord(List<PatientGroupDTO> patientGroupDtos) {
        if (CollectionUtil.isEmpty(patientGroupDtos)) {
            return;
        }
        // 获取医生信息
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorUcIdList(patientGroupDtos.stream().map(PatientGroupDTO::getUcDoctorId).collect(Collectors.toList()));
        Map<Long, Long> doctorMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, DoctorVO::getId));
        // 获取患者信息
        List<PatientVO> patientVOList = patientFacadePlus.selectByUcUserIds(patientGroupDtos.stream().map(PatientGroupDTO::getUcPatientId).collect(Collectors.toList()));
        Map<Long, Long> patientMap = patientVOList.stream().collect(Collectors.toMap(PatientVO::getUcUserId, PatientVO::getId));

        patientGroupDtos.forEach(patientGroupDTO -> {
            ActionProcessEventContent actionProcessEventContent = new ActionProcessEventContent();
            actionProcessEventContent.setUcDoctorId(patientGroupDTO.getUcDoctorId());
            actionProcessEventContent.setUcPatientId(patientGroupDTO.getUcPatientId());
            actionProcessEventContent.setDoctorId(doctorMap.get(patientGroupDTO.getUcDoctorId()));
            actionProcessEventContent.setPatientId(patientMap.get(patientGroupDTO.getUcPatientId()));
            patientGroupDTO.setPatientId(patientMap.get(patientGroupDTO.getUcPatientId()));
            patientGroupDTO.setDoctorId(doctorMap.get(patientGroupDTO.getUcDoctorId()));
            actionProcessEventContent.setBusinessDetail(JSON.toJSONString(patientGroupDTO));
            String businessId = patientGroupDTO.getUcPatientId() + StrUtil.DASHED + patientGroupDTO.getUcDoctorId() + StrUtil.DASHED + patientGroupDTO.getGroupId() + StrUtil.DASHED + patientGroupDTO.getPrescriptionOnline();
            eventTraceSDK.preSaveBusinessEventRecord(new PatientSignSaveScaleRecordEvent(), new PatientSignSaveScaleRecordFactory(businessId, actionProcessEventContent, false));
        });
    }

    private Date getMedicationDate(List<MedicationCyclePlan> medicationCyclePlans, Integer prescriptionOnline) {
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            return new Date();
        }
        List<MedicationCyclePlan> medicationList = medicationCyclePlans.stream().sorted(Comparator.comparing(MedicationCyclePlan::getMedicationStartTime)).collect(Collectors.toList());
        Map<String, List<MedicationCyclePlan>> cycleMap = medicationList.stream().collect(Collectors.groupingBy(item -> item.getSkuCode() + StrUtil.DASHED + item.getSkuName()));
        List<Date> dateList = new ArrayList<>();
        for (String skuCodeName: cycleMap.keySet()) {
            List<MedicationCyclePlan> medicationCyclePlanList = cycleMap.get(skuCodeName);
            if (CollectionUtil.isNotEmpty(medicationCyclePlanList)) {
                Optional<Date> min = medicationCyclePlanList.stream().map(MedicationCyclePlan::getMedicationStartTime).min(Date::compareTo);
                min.ifPresent(dateList::add);
            }
        }
        Optional<Date> max = dateList.stream().max(Date::compareTo);
        return max.orElseGet(Date::new);
    }

    private Boolean checkAllSignStatus(Integer prescriptionOnline, List<String> skuCodes, List<String> skuNames, List<MedicationCyclePlan> medicationCyclePlans,String projectCode) {
        Set<String> skuCodeSet = medicationCyclePlans.stream().map(MedicationCyclePlan::getSkuCode).collect(Collectors.toSet());
        Set<String> skuNameSet = medicationCyclePlans.stream().map(MedicationCyclePlan::getSkuName).collect(Collectors.toSet());

        //TODO 开方入组和扫码入组区分，不同点进行rule的规则配置
        //更年期项目入组时没有商品信息，以动作表配置的商品进行判断，且如果里面有一个符合就进行生成4、8阶段。
        log.info("判断签收埋点数据是否走更年期prescriptionOnline：{} projectCode：{} recordProjectCodeList：{}", prescriptionOnline, projectCode, recordProjectCodeList);
        if (Boolean.TRUE.equals(PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) && Objects.nonNull(projectCode) && recordProjectCodeList.contains(projectCode)) {
            //特殊项目模板
            boolean anyMatch = skuCodes.stream().anyMatch(recordProjectSkuList::contains);
            log.info("特殊模板签收埋点判断recordProjectCodeList：{} projectCode：{}  recordProjectSkuList：{} skuCodes：{} anymatch:{}", recordProjectCodeList, projectCode, recordProjectSkuList, skuCodes, anyMatch);
            return !anyMatch;
        }

        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline) && skuCodeSet.containsAll(new HashSet<>(skuCodes))) {
            return false;
        }
        if (PrecriptionOnlineTypeEnum.isOffine(prescriptionOnline) && skuNameSet.containsAll(new HashSet<>(skuNames))) {
            return false;
        }
        return true;
    }

    private List<MedicationCyclePlan> getMedicationCyclePlans(List<String> skuCodes, List<String> skuNames, PatientGroupDTO patientGroupdto, Integer prescriptionOnline, DoctorJoinProjectInfoDTO doctorJoinProjectInfoDTO) {
        List<Long> ucDoctorIdList = Collections.singletonList(patientGroupdto.getUcDoctorId());
        List<Long> ucPatientIdList = Collections.singletonList(patientGroupdto.getUcPatientId());
        Date joinTime = DateUtils.getYearMonthDayDate(doctorJoinProjectInfoDTO.getJoinTime());
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            return medicationCyclePlanService.getMedicationCycleByConditon(ucPatientIdList, ucDoctorIdList, skuCodes, null, MedicationCycleStatusEnum.EFFECTIVE.getCode(), prescriptionOnline, joinTime, doctorJoinProjectInfoDTO.getProjectEndTime());
        } else {
            return medicationCyclePlanService.getMedicationCycleByConditon(ucPatientIdList, ucDoctorIdList, null, skuNames, MedicationCycleStatusEnum.EFFECTIVE.getCode(), prescriptionOnline, joinTime, doctorJoinProjectInfoDTO.getProjectEndTime());
        }

    }

    private List<PatientGroupDTO> getPatientGroupGroupDtos(Long ucDoctorId, Long ucPatientId, List<ActivityProjectPatientGroupSimpleVO> patientGroupBatchPost, Integer prescriptionOnline) {
        return patientGroupBatchPost.stream().map(item -> {
            PatientGroupDTO patientGroupDto = new PatientGroupDTO();
            patientGroupDto.setUcPatientId(ucPatientId);
            patientGroupDto.setUcDoctorId(ucDoctorId);
            patientGroupDto.setGroupId(item.getId());
            patientGroupDto.setPrescriptionOnline(prescriptionOnline);
            patientGroupDto.setObservationId(item.getId());
            patientGroupDto.setProjectId(item.getProjectId());
            patientGroupDto.setProjectCode(item.getProjectCode());
            return patientGroupDto;
        }).collect(Collectors.toList());
    }

    private List<ActivityProjectPatientGroupSimpleVO> batchGetPatientGroup(List<Long> ucDoctorIds, List<Long> ucPatientIds) {
        ActivityProjectPatientBatchQueryRequest request = new ActivityProjectPatientBatchQueryRequest();
        request.setUcDoctorId(ucDoctorIds);
        request.setUcPatientId(ucPatientIds);
        return ucUserFacadePlus.getPatientGroupBatchPost(request);
    }

    /**
     * 处理线下药品签收后逻辑（补充诊疗记录即默认购买和签收）
     * @param ucDoctorId
     * @param ucPatientId
     */
    public void handlePreSendAfterSignOffline(Long ucDoctorId, Long ucPatientId) {
        log.info("线下签收处理ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return;
        }
        MedicationCyclePlanReq medicationCyclePlanReq = new MedicationCyclePlanReq();
        medicationCyclePlanReq.setUcDoctorId(ucDoctorId);
        medicationCyclePlanReq.setUcPatientId(ucPatientId);
        handPatientFollowPhase(Collections.singletonList(medicationCyclePlanReq), PrecriptionOnlineTypeEnum.OFFLINE.getValue());
    }
}
