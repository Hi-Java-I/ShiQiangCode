package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.vo.activityGroup.ActivityGroupPatientDetailVO;
import com.drstrong.health.common.vo.prescription.ActivityRecordBO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanBySerialNumsDTO;
import com.drstrong.health.followup.remote.domain.vo.ActivityTemplateInfoVO;
import com.drstrong.health.followup.remote.domain.vo.FollowupPlanBySerialNumsVO;
import com.drstrong.health.followupengine.remote.domain.dto.ActivityTemplateListDTO;
import com.drstrong.health.followupengine.remote.domain.vo.ActivityTemplateListVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.bo.recommend.activity.PresActivityRelationBO;
import com.naiterui.ehp.bp.constants.ActivityTemplateConstant;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dto.ActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RecomAndActivityDTO;
import com.naiterui.ehp.bs.recommend.enums.ActivityStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.PresAccountStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.mapper.ActivityRecordMapper;
import com.naiterui.ehp.bs.recommend.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.recommend.mapper.ActivityTemplateRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecomDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IFollowFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IRemoter;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.util.Constants;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.util.UserUtils;
import com.naiterui.ehp.bs.recommend.vo.activity.*;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;


@Service
@Slf4j
public class ActivityRecordServiceImpl extends ServiceImpl<ActivityRecordMapper, ActivityRecord> implements IActivityRecordService {

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    private static final Logger logger = LoggerFactory.getLogger(ActivityRecordServiceImpl.class);

    @Autowired
    private ActivityRecordMapper activityRecordMapper;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;
    @Autowired
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;
    @Autowired
    private IDrMedicationRecomOfflineService offlineService;

    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private ActivityTemplateMapper activityTemplateMapper;

    @Autowired
    private ActivityTemplateRelationMapper activityTemplateRelationMapper;

    @Autowired
    private IFollowFeignClient followFeignClient;

    @Autowired
    private PrescriptionRecomDiagnosisMapper prescriptionRecomDiagnosisMapper;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Value("${recommend.activity.template.customSorting}")
    private String customSorting;

    @Override
    public PageVO<ActivityVO> getActivityListPage(ActivityDTO activityDTO) {
        Page<Long> pageParam = new Page<>(activityDTO.getPageNo(), activityDTO.getPageSize());
        IPage<ActivityVO> page = activityRecordMapper.getActivityListPage(pageParam, activityDTO);
        Map<Long, List<MedicationRecomDetail>> detailGroup = null;
        if (CollectionUtils.isNotEmpty(page.getRecords())) {
            List<Long> recomIds = page.getRecords().stream().map(ActivityVO::getRecommendId).collect(Collectors.toList());
            //线下活动->药品列表
            if (activityDTO.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE)) {
                List<MedicationRecomDetail> detailList = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(recomIds, PrescriptionConstant.PRES_OFFLINE);
                detailGroup = detailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
            }
            Map<Long, List<MedicationRecomDetail>> finalDetailGroup = detailGroup;
            page.getRecords().forEach(s -> {
                if (activityDTO.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE)) {
                    List<ActivityMedicationVO> medication = new ArrayList<>();
                    if (null != finalDetailGroup.get(s.getRecommendId())) {
                        finalDetailGroup.get(s.getRecommendId()).forEach(r -> {
                            ActivityMedicationVO medicationVO = new ActivityMedicationVO();
                            medicationVO.setId(r.getId());
                            medicationVO.setMedicationName(r.getName());
                            medication.add(medicationVO);
                        });
                    }
                    s.setMedication(medication);
                }
                Date purchaseTime = DateUtil.parseStrToDateTime(s.getPurchaseTime());
                if (s.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE)) {
                    s.setPurchaseTime(DateUtil.formatDate(purchaseTime, DateUtil.DATE_FORMAT));
                } else {
                    s.setPurchaseTime(DateUtil.formatDate(purchaseTime, DateUtil.DATE_TIME_FORMAT));
                }
                if (null != s.getAccountStatus() && s.getAccountStatus() < PresAccountStatusEnum.NOT_SETTLEMENT.getCode()) {
                    s.setAssertAccountTime(null);
                }
            });

        }
        return PageVO.newBuilder()
                .pageNo((int) page.getCurrent())
                .pageSize((int) page.getSize())
                .totalCount((int) page.getTotal())
                .result(page.getRecords())
                .build();
    }

    @Override
    public ActivityRecord getActivityByPresIdAndType(Long presOfflineId, int presType) {
        AssertUtils.notNull(presOfflineId, "处方id不能为空");
        return this.getOne(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getRecommendId, presOfflineId)
                .eq(ActivityRecord::getActivityType, presType).eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY));
    }

    @Override
    public List<ActivityRecord> listByPresIdsAndType(List<Long> presIds, int presType) {
        return this.list(Wrappers.<ActivityRecord>lambdaQuery()
                .in(ActivityRecord::getRecommendId, presIds).eq(ActivityRecord::getActivityType, presType).eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY));
    }

    @Override
    public List<PresActivityRelationBO> batchGetOnLinePresActivityStatus(List<Long> presIds) {
        List<PresActivityRelationBO> bos = new ArrayList<>();
        // 查询线上关联了活动的处方信息
        List<ActivityRecord> relations = this.list(Wrappers.<ActivityRecord>lambdaQuery()
                .in(ActivityRecord::getRecommendId, presIds)
                .eq(ActivityRecord::getActivityType, PrescriptionConstant.PRES_ONLINE)
                .eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY)
                .select(ActivityRecord::getCureStatus, ActivityRecord::getAccountStatus, ActivityRecord::getId, ActivityRecord::getRecommendId));

        // 先处理关联的处方信息
        if (CollectionUtils.isNotEmpty(relations)) {
            relations.forEach(i -> handleActivityPres(bos, i));
            // 移除掉打了临观标签的数据  activityPresIds不会为空不用判断
            List<Long> activityPresIds = relations.stream().map(ActivityRecord::getRecommendId).collect(Collectors.toList());
            presIds.removeAll(activityPresIds);
        }
        // 处理剩下的未关联的处方信息
        if (CollectionUtils.isNotEmpty(presIds)) {
            // 查询是否关联推荐处方  以及是否修改
            List<MedicationRecom> list = drMedicationRecomService.list(Wrappers.<MedicationRecom>lambdaQuery()
                    .in(MedicationRecom::getId, presIds)
                    .select(MedicationRecom::getId, MedicationRecom::getPrescriptionSource, MedicationRecom::getIsModify));
            Map<Long, List<MedicationRecom>> presIdToPresMap = list.stream().collect(Collectors.groupingBy(MedicationRecom::getId));
            presIds.forEach(i -> handleRecomPres(bos, presIdToPresMap, i));
        }

        return bos;
    }

    private void handleRecomPres
            (List<PresActivityRelationBO> bos, Map<Long, List<MedicationRecom>> presIdToPresMap, Long i) {
        PresActivityRelationBO bo = new PresActivityRelationBO();
        bos.add(bo);
        bo.setPrescriptionId(i);
        bo.setPrescriptionType(PrescriptionConstant.PRES_ONLINE);
        List<MedicationRecom> recoms = presIdToPresMap.get(i);
        if (CollectionUtils.isNotEmpty(recoms)) {
            // 处方来源不是推荐方时无标记   处方来源：1推荐方 2常用方 4新建处方
            if (recoms.get(0).getPrescriptionSource() == null || recoms.get(0).getPrescriptionSource() != 1) {
                bo.setActivityFlag(PrescriptionConstant.ORDER_NO_SIGN);
            } else {
                // 处方来源=1时候查看推荐方是否修改  (is_modify 是否修改 0否 1是 2不记修改)
                if (recoms.get(0).getIsModify() == 1) {
                    bo.setActivityFlag(PrescriptionConstant.ORDER_RECOM_MODIFIED);
                } else {
                    bo.setActivityFlag(PrescriptionConstant.ORDER_RECOM_UNMODIFIED);
                }
            }
        }
    }

    private void handleActivityPres(List<PresActivityRelationBO> bos, ActivityRecord i) {
        PresActivityRelationBO bo = new PresActivityRelationBO();
        bos.add(bo);
        bo.setPrescriptionId(i.getRecommendId());
        bo.setCureStatus(i.getCureStatus());
        bo.setAccountStatus(i.getAccountStatus());
        bo.setPrescriptionType(PrescriptionConstant.PRES_ONLINE);
        // 默认返回结束状态，当为治疗中时展示返回3
        bo.setActivityFlag(PrescriptionConstant.ORDER_ACTIVITY_END);
        if (i.getCureStatus() == PrescriptionConstant.CURE_STATUS_CURING) {
            bo.setActivityFlag(PrescriptionConstant.ORDER_ACTIVITY_CURING);
        }
    }

    @Override
    public ActivityDetailVO getActivityDetailById(Long activityId) throws BusinessException {
        ActivityRecord activityRecord = activityRecordMapper.selectById(activityId);
        AssertUtils.notNull(activityRecord, "活动不存在");
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(null, activityRecord.getPatientId());
        ActivityDetailVO activityDetailVO = new ActivityDetailVO();
        //患者信息
        PatientInfoVO patientInfoVO = new PatientInfoVO();
        patientInfoVO.setId(userInfo.getPatient().getId());
        patientInfoVO.setGender(userInfo.getPatient().getGender());
        patientInfoVO.setPatientAge(userInfo.getPatient().getAge());
        patientInfoVO.setPatientAgeUnit(userInfo.getPatient().getPreciseAgeUnit());
        patientInfoVO.setPatientName(activityRecord.getPatientName());
        List<DrMedicationRecomDiagnosis> medicationRecomDiagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAndType(activityRecord.getRecommendId(), activityRecord.getActivityType());
        List<Diagnosis> diagnosisList = new ArrayList<>();
        medicationRecomDiagnosisList.forEach(d -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getId());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            diagnosisList.add(diagnosis);
        });
        patientInfoVO.setDiagnoses(diagnosisList);
        //处方信息
        PrescriptionInfoVO prescriptionInfoVO = new PrescriptionInfoVO();
        prescriptionInfoVO.setType(activityRecord.getActivityType());
        prescriptionInfoVO.setSerialNumber(activityRecord.getSerialNumber());
        List<String> detailList = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(activityRecord.getRecommendId(), activityRecord.getActivityType());
        prescriptionInfoVO.setMedicationList(detailList);
        if (activityRecord.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE)) {
            prescriptionInfoVO.setPurchaseTime(DateUtil.formatDate(activityRecord.getPurchaseTime(), DateUtil.DATE_FORMAT));
        } else {
            prescriptionInfoVO.setPurchaseTime(DateUtil.formatDate(activityRecord.getPurchaseTime(), DateUtil.DATE_TIME_FORMAT));
        }
        prescriptionInfoVO.setPrescriptionId(activityRecord.getRecommendId());
        prescriptionInfoVO.setPrescriptionName(activityRecord.getPrescriptionName());
        //临观信息
        ClinicalObservationInfoVO clinicalObservationInfoVO = new ClinicalObservationInfoVO();
        Integer surveyCount = doctorFeignClient.getSurveyCount(activityRecord.getRecommendId(), activityRecord.getActivityType());
        logger.info("活动处方量表数量：{}", surveyCount);
        clinicalObservationInfoVO.setObserveScale(surveyCount > 0 ? 1 : 0);
        clinicalObservationInfoVO.setObserveCheckList(emrFeignClient.getCheckListIfUpload(activityRecord.getSerialNumber()));
        clinicalObservationInfoVO.setCureStatus(activityRecord.getCureStatus());
        clinicalObservationInfoVO.setAccountStatus(activityRecord.getAccountStatus());
        clinicalObservationInfoVO.setAssertAccountTime(activityRecord.getAssertAccountTime());
        activityDetailVO.setPatientInfo(patientInfoVO);
        activityDetailVO.setPrescriptionInfo(prescriptionInfoVO);
        activityDetailVO.setClinicalObservationInfo(clinicalObservationInfoVO);
        return activityDetailVO;
    }

    @Override
    public PageResult<ActivityInfoBO> getActivityInfoPage(ActivityInfoDTO activityInfoDTO) {
        Integer activityType = activityInfoDTO.getActivityType();
        AssertUtils.notNull(activityType, "活动类型不能为空");
        // 以医生用户中心id为条件查询
        Integer pageSize = activityInfoDTO.getPageSize();
        Integer pageNo = activityInfoDTO.getPageNo();
        Page<Long> pageParam = new Page<>(pageNo, pageSize);
        IPage<ActivityInfoBO> activityInfoPage = activityRecordMapper.getActivityInfoPage(pageParam, activityInfoDTO);
        List<ActivityInfoBO> activityInfoBOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(activityInfoPage.getRecords())) {
            activityInfoPage.getRecords().forEach(activity -> {
//                ActivityInfoBO activityInfoBO = BeanMapper.map(activity, ActivityInfoBO.class);
                //设置诊断相关信息
                List<DrMedicationRecomDiagnosis> diagnosisList = drMedicationRecomDiagnosisService.listByPresIdAndType(activity.getRecommendId(), activity.getActivityType());
                if(CollectionUtils.isNotEmpty(diagnosisList)){
                    List<DiagnosisRecomBO> diagnosisInfoList= Lists.newArrayListWithCapacity(diagnosisList.size());;
                    for (DrMedicationRecomDiagnosis drMedicationRecomDiagnosis : diagnosisList) {
                        DiagnosisRecomBO diagnosisRecomBO = new DiagnosisRecomBO();
                        diagnosisRecomBO.setDiagnosisName(drMedicationRecomDiagnosis.getName());
                        diagnosisRecomBO.setRemark(drMedicationRecomDiagnosis.getRemark());
                        diagnosisInfoList.add(diagnosisRecomBO);
                    }
                    activity.setDiagnosisInfoList(diagnosisInfoList);
                }
                if (activity.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE)) {
                    //查询药品列表
                    List<String> nameList = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(activity.getRecommendId(), PrescriptionConstant.PRES_OFFLINE);
                    activity.setMedicineList(nameList);
                }
                if (activity.getActivityType().equals(PrescriptionConstant.PRES_OFFLINE) && Objects.nonNull(activity.getPurchaseTime())) {
                    Date purchaseTime = DateUtil.parseStrToDate(activity.getPurchaseTime());
                    activity.setPurchaseTime(DateUtil.formatDate(purchaseTime, DateUtil.DATE_FORMAT));
                }
                if (null != activity.getAccountStatus() && activity.getAccountStatus() < PresAccountStatusEnum.NOT_SETTLEMENT.getCode()) {
                    activity.setAssertAccountTime(null);
                }
                if (null != activity.getCureStatus() && activity.getCureStatus() < 1) {
                    activity.setAssertCureTime(null);
                }
                activity.setActivityStatus(Objects.equals(activity.getTemplateStatus(), 1) ? ActivityStatusEnum.OFF.getStatus() : 0);
                activity.setObserveScale(0);
                activity.setObserveCheckList(0);
                activity.setObserveCheckListItem(0);
                activityInfoBOList.add(activity);
            });

            // 设置关联随访ID
            List<String> serialNums = activityInfoBOList.stream().filter(i -> StrUtil.isNotEmpty(i.getSerialNumber()))
                    .map(ActivityInfoBO::getSerialNumber).collect(Collectors.toList());
            FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNums);
            CommonResponse<List<FollowupPlanBySerialNumsVO>> commonResponse = followupServiceApi.getPlanIdsBySerialNumbers(dto);
            log.info("调用随访服务根据处方笺编号查询随访计划ID，入参dto={}, response={}", dto, commonResponse);
            if (commonResponse.isSuccess() && CollectionUtil.isNotEmpty(commonResponse.getData())) {
                Map<String, FollowupPlanBySerialNumsVO> numsVOMap = commonResponse.getData().stream().collect(toMap(FollowupPlanBySerialNumsVO::getSerialNumber, j -> j));
                for (ActivityInfoBO activityInfoBO : activityInfoBOList) {
                    if (numsVOMap.get(activityInfoBO.getSerialNumber()) != null
                            && CollectionUtil.isNotEmpty(numsVOMap.get(activityInfoBO.getSerialNumber()).getFollowupPlanIds())) {
                        activityInfoBO.setFollowupPlanIds(numsVOMap.get(activityInfoBO.getSerialNumber()).getFollowupPlanIds());
                        activityInfoBO.setDaPlanId(numsVOMap.get(activityInfoBO.getSerialNumber()).getFollowupPlanIds().get(0));
                    }
                }
            }
        }
        return new PageResult<>(activityInfoBOList, (int) activityInfoPage.getTotal(), (int) activityInfoPage.getSize(), (int) activityInfoPage.getCurrent());
    }

    @Override
    public ActivityRecord getPresActivityRelation(String serialNumber) {
        List<ActivityRecord> records = this.list(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, serialNumber).eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY));
        if (CollectionUtils.isNotEmpty(records)) {
            return records.get(0);
        }
        return new ActivityRecord();
    }

    @Override
    public boolean updateCureStatus(Long activityId, Long recommendId,Integer prescriptionType, Integer cureStatus) throws BusinessException {
        // 校验医助身份
        Long ucUserId = UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);
        AssertUtils.notNull(PresCureStatusEnum.getPresCureStatusEnum(cureStatus),"判定治疗状态不正确");
        Date now = DateUtil.getCurrentDate();
        ActivityRecord activityRecord;
        boolean result = false;
        String serialNumber = "";

        //线上处方判定，非临观活动处方
        if(null != recommendId && null != prescriptionType){
            if(Objects.equals(PrescriptionConstant.PRES_ONLINE, prescriptionType)){
                MedicationRecom recom = drMedicationRecomService.getMedicationRecomInfo(recommendId);
                AssertUtils.notNull(recom, "处方不存在");
                serialNumber = recom.getSerialNumber();
            } else {
                DrMedicationRecomOffline recomOffline = offlineService.getById(recommendId);
                AssertUtils.notNull(recomOffline, "处方不存在");
                serialNumber = recomOffline.getSerialNumber();
            }
            activityRecord = this.getOne(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, serialNumber));
            boolean addRecord = false;
            if(null == activityRecord){
                activityRecord = new ActivityRecord();
                addRecord = true;
            }
            activityRecord.setCureStatus(cureStatus);
            activityRecord.setAssertCureTime(now);
            activityRecord.setAssertCureBy(ucUserId);
            if(addRecord){
                activityRecord.setRecommendId(recommendId);
                activityRecord.setSerialNumber(serialNumber);
                activityRecord.setPrescriptionActivityType(PrescriptionConstant.NO_PRES_ACTIVITY);
                activityRecord.setEffectiveStatus(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
                activityRecord.setActivityType(prescriptionType);
                activityRecord.setCreatedBy(ucUserId);
                result = this.save(activityRecord);
            } else{
                activityRecord.setChangedAt(now);
                activityRecord.setChangedBy(ucUserId);
                result = this.update(activityRecord, Wrappers.<ActivityRecord>lambdaUpdate().eq(ActivityRecord::getSerialNumber, serialNumber));
            }
        } else {
            activityRecord = this.baseMapper.selectById(activityId);
            AssertUtils.notNull(activityRecord, "活动记录不存在");
            if (cureStatus > PresCureStatusEnum.CURE_ING.getCode()) {
                activityRecord.setAccountStatus(PresAccountStatusEnum.WAIT_SETTLEMENT.getCode());
            } else if (cureStatus < PresCureStatusEnum.CURATIVE.getCode()){
                activityRecord.setAccountStatus(PresAccountStatusEnum.WAIT_ASSERT.getCode());
            }
            activityRecord.setId(activityId);
            activityRecord.setCureStatus(cureStatus);
            activityRecord.setAssertCureTime(now);
            activityRecord.setAssertCureBy(ucUserId);
            activityRecord.setChangedAt(now);
            activityRecord.setChangedBy(ucUserId);
            result = this.updateById(activityRecord);
        }
        return result;
    }

    @Override
    public boolean updateAccountStatus(Long activityId, Integer accountStatus) throws BusinessException {
        // 校验医助身份
        AssertUtils.notNull(PresAccountStatusEnum.getPresAccountStatusEnum(accountStatus),"判定结算状态不正确");
        Long ucUserId = UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);
        Date now = DateUtil.getCurrentDate();
        ActivityRecord activityRecord = this.baseMapper.selectById(activityId);
        AssertUtils.notNull(activityRecord, "活动记录不存在");
        AssertUtils.notTrue(activityRecord.getEffectiveStatus().equals(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST)
                || activityRecord.getCureStatus() < 2, "当前活动记录不可判定结算");
        activityRecord.setId(activityId);
        activityRecord.setAccountStatus(accountStatus);
        if (accountStatus >= PresAccountStatusEnum.ONLINE_SETTLEMENT.getCode()) {
            if (activityRecord.getActivityType().equals(PrescriptionConstant.PRES_ONLINE)) {
                activityRecord.setAccountStatus(PresAccountStatusEnum.ONLINE_SETTLEMENT.getCode());
            } else {
                activityRecord.setAccountStatus(PresAccountStatusEnum.OFFLINE_SETTLEMENT.getCode());
            }
        }
        activityRecord.setAssertAccountTime(now);
        activityRecord.setAssertAccountBy(ucUserId);
        activityRecord.setChangedAt(now);
        activityRecord.setChangedBy(ucUserId);

        // 记录处方快照  category 业务类型：1 处方 2 订单 3 线下处方开方时快照  4 线下处方结算时  5 线上处方结算时
        Integer category = activityRecord.getActivityType() == 0 ? 5 : 4;
        recomUtil.pushRecomDept(category, activityRecord.getDoctorId(), activityRecord.getSerialNumber(), activityRecord.getRecommendId());

        return this.updateById(activityRecord);
    }

    @Override
    public PageResult<ActivityInfoBO> getActivityPage(ActivityInfoDTO activityDTO) {
        // 校验医助身份
        UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);
        return this.getActivityInfoPage(activityDTO);
    }

    @Override
    public PresActivityInfoBO getPresActivityInfoBySerialNumber(String serialNumber) {
        PresActivityInfoBO bo = new PresActivityInfoBO();
        bo.setSerialNumber(serialNumber);
        if (!StringUtils.isEmpty(serialNumber)) {
            ActivityRecord activity = this.getActivityBySerialNumber(serialNumber);
            if (activity != null) {
                bo = BeanMapper.map(activity, PresActivityInfoBO.class);
            }
            DrMedicationRecomOffline offline = offlineService.getPresBySerialNumber(serialNumber);
            if (offline != null) {
                // 先查询线下
                bo.setMedicationCycle(offline.getMedicineCycle());
                bo.setPrescriptionId(offline.getId());
                bo.setPatientProfileId(offline.getPatientProfileId());
                bo.setPrescriptionType(PrescriptionConstant.PRES_OFFLINE);
                // 线下需要查询互联网医院
                Integer agencyId = doctorFeignClient.getDoctorAgencyId(offline.getDoctorId());
                bo.setAgencyId(agencyId);
                bo.setDoctorId(offline.getDoctorId());
                bo.setUcDoctorId(offline.getUcDoctorId());
                bo.setPatientId(offline.getPatientId());
                bo.setUcPatientId(offline.getUcPatientId());
                Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(offline.getPatientId()
                        , null, offline.getDoctorId(), null));
                if (result.isSuccess()) {
                    UserInfoVO userInfoVO = result.getData();
                    if (userInfoVO != null) {
                        bo.setDoctorName(userInfoVO.getDoctorName());
                        bo.setPatientName(userInfoVO.getPatientName());
                    }
                }
            } else {
                // 再查询线上
                MedicationRecom recom = drMedicationRecomService.getOnlinePresInfoBySerialNumber(serialNumber);
                if (recom == null) {
                    return null;
                }
                bo.setPrescriptionId(recom.getId());
                bo.setPrescriptionType(PrescriptionConstant.PRES_ONLINE);
                bo.setPatientProfileId(recom.getPatientProfileId());
                if (activity == null) {
                    // 如果不是临观活动  则继续查询
                    bo.setAgencyId(recom.getAgencyId());
                    bo.setDoctorId(recom.getDoctorId());
                    bo.setUcDoctorId(recom.getUcDoctorId());
                    bo.setPatientId(recom.getPatientId());
                    bo.setUcPatientId(recom.getUcPatientId());
                    Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(recom.getPatientId()
                            , null, recom.getDoctorId(), null));
                    if (result.isSuccess()) {
                        UserInfoVO userInfoVO = result.getData();
                        if (userInfoVO != null) {
                            bo.setDoctorName(userInfoVO.getDoctorName());
                            bo.setPatientName(userInfoVO.getPatientName());
                        }
                    }
                    // 线上需要查询处方笺中的患者姓名
                    DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recom.getId());
                    if (recomInfo != null) {
                        bo.setPatientName(recomInfo.getPatientName());
                    }
                }
            }
        }
        return bo;
    }

    @Override
    public ActivityRecord getActivityBySerialNumber(String serialNumber) {
        AssertUtils.notTrue(StringUtils.isEmpty(serialNumber), "处方笺编号不能为空");
        return this.getOne(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, serialNumber).eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY));
    }

    @Override
    public ActivityVO getActivityById(Long id) {
        ActivityRecord activityRecord = this.baseMapper.selectById(id);
        AssertUtils.notNull(activityRecord, "活动不存在");
        ActivityVO vo = BeanMapper.map(activityRecord, ActivityVO.class);
        return vo;
    }

    @Override
    public boolean updateActivityDaPlanId(String serialNumber, Long daPlanId) {
        AssertUtils.notTrue(StringUtils.isEmpty(serialNumber) || daPlanId == null, "处方笺编号和随访计划id不能为空");
        return this.update(Wrappers.<ActivityRecord>lambdaUpdate().eq(ActivityRecord::getSerialNumber, serialNumber).set(ActivityRecord::getDaPlanId, daPlanId));
    }

    @Override
    public ActivityRecordBO getActivityRecordInfo(String serialNumber) {
        ActivityRecord record = this.getOne(Wrappers.<ActivityRecord>lambdaQuery()
                .eq(ActivityRecord::getSerialNumber, serialNumber)
                .eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.YES_PRES_ACTIVITY));
        if (record != null) {
            ActivityRecordBO bo = BeanMapper.map(record, ActivityRecordBO.class);
            bo.setActivityRecordId(record.getId());
            return bo;
        }
        return new ActivityRecordBO();
    }

    @Override
    public ActivityRecord getActivityRecordFromAll(String serialNumber) {
        return this.getOne(Wrappers.<ActivityRecord>lambdaQuery()
                .eq(ActivityRecord::getSerialNumber, serialNumber)
                .eq(ActivityRecord::getEffectiveStatus, YesNoEnum.YES.getValue()));
    }

    @Override
    public boolean getRecomOfflineFlag(Long doctorId,Long patientId,String times) {
        if(StringUtils.isEmpty(times)){
          times=Date.from(LocalDateTime.now(ZoneId.systemDefault()).plusHours(-1).atZone(ZoneId.systemDefault()).toInstant()).getTime()+"";
        }
        Wrapper<DrMedicationRecomOffline> gt = Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getDoctorId, doctorId)
                .eq(DrMedicationRecomOffline::getPatientId,patientId)
                .eq(DrMedicationRecomOffline::getDeleteFlag,false)
                .gt(DrMedicationRecomOffline::getCreatedAt, new Date(Long.valueOf(times)));
        return offlineService.count(gt)>0?true:false;
    }

    @Override
    public ActivityRecord getActivityRecordWithValidGroup(Long recommendId) {
        LambdaQueryWrapper<ActivityRecord> activityRecordLambdaQueryWrapper = Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getRecommendId, recommendId)
                .eq(ActivityRecord::getEffectiveStatus, YesNoEnum.YES.getValue())
                .ne(ActivityRecord::getActivityTemplateId, YesNoEnum.NO.getValue())
                .orderByDesc(ActivityRecord::getCreatedAt)
                .last("limit 1");
        ActivityRecord activityRecord = activityRecordMapper.selectOne(activityRecordLambdaQueryWrapper);
        if (Objects.isNull(activityRecord)) {
            return null;
        }

        ActivityGroupPatientDetailVO activityGroupPatientDetailVO = doctorFeignClient.queryBySerialNumber(activityRecord.getSerialNumber());
        if (Objects.nonNull(activityGroupPatientDetailVO) && Objects.equals(activityGroupPatientDetailVO.getPushFlag(), YesNoEnum.NO.getValue())) {
            return activityRecord;
        }
        return null;
    }

    @Override
    public ActivityRecord getActivityRecordWithValidGroupBySerialNum(String serialNumber) {
        LambdaQueryWrapper<ActivityRecord> activityRecordLambdaQueryWrapper = Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, serialNumber)
                .eq(ActivityRecord::getEffectiveStatus, YesNoEnum.YES.getValue())
                .ne(ActivityRecord::getActivityTemplateId, YesNoEnum.NO.getValue())
                .orderByDesc(ActivityRecord::getCreatedAt)
                .last("limit 1");
        ActivityRecord activityRecord = activityRecordMapper.selectOne(activityRecordLambdaQueryWrapper);
        if (Objects.isNull(activityRecord)) {
            return null;
        }

        ActivityGroupPatientDetailVO activityGroupPatientDetailVO = doctorFeignClient.queryBySerialNumber(serialNumber);
        if (Objects.nonNull(activityGroupPatientDetailVO) && Objects.equals(activityGroupPatientDetailVO.getPushFlag(), YesNoEnum.NO.getValue())) {
            return activityRecord;
        }
        return null;
    }

    @Override
    public List<ActivityRecordBaseInfoVO> getActivityRecordList(Integer agencyId, String activityDiagnosisIds) {
        List<ActivityRecordBaseInfoVO> returnList = new ArrayList<>();
        if (agencyId == null) {
            return returnList;
        }
        List<Long> activityTemplateIdList = new ArrayList<>();
        if (null != activityDiagnosisIds && !Objects.equals("", activityDiagnosisIds)) {
            List<String> activityDiagnosisIdListStr = Arrays.stream(activityDiagnosisIds.split(",")).collect(Collectors.toList());
            List<Long> activityDiagnosisIdList = activityDiagnosisIdListStr.stream().map(Long::parseLong).collect(Collectors.toList());
            activityTemplateIdList = prescriptionRecomDiagnosisMapper.selectActivitayTemplateIdByDiagnosisList(activityDiagnosisIdList);
            if (CollUtil.isEmpty(activityTemplateIdList)) {
                return returnList;
            }
        }
        Date now = new Date();
        LambdaQueryWrapper<ActivityTemplate> activityTemplateLambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getTemplateStatus, ActivityTemplateConstant.COMMON_TEMPLATE_STATUS)
                .eq(ActivityTemplate::getAgencyId, agencyId)
                .in(CollUtil.isNotEmpty(activityTemplateIdList), ActivityTemplate::getId, activityTemplateIdList)
                .le(ActivityTemplate::getBeginTime, now)
                .ge(ActivityTemplate::getEndTime, now)
                .orderByDesc(ActivityTemplate::getBeginTime);
        List<ActivityTemplate> list = activityTemplateMapper.selectList(activityTemplateLambdaQueryWrapper);
        if (CollUtil.isNotEmpty(list)) {
            list = customSortList(list);
            list.forEach(l -> {
                ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
                BeanUtils.copyProperties(l, vo);
                vo.setActivityId(l.getId());
                vo.setActivityStatus(ActivityStatusEnum.IN_PROGRESS.getStatus());
                returnList.add(vo);
            });
        }
        return returnList;
    }

    private List<ActivityTemplate> customSortList(List<ActivityTemplate> list) {
        if (StringUtils.isEmpty(customSorting)) {
            return list;
        }
        List<Long> fixedRanking = Arrays.stream(customSorting.split(",")).map(Long::parseLong).collect(Collectors.toList());
        List<ActivityTemplate> returnList = new ArrayList<>(list.size());
        List<ActivityTemplate> topSortList = new ArrayList<>(fixedRanking.size());
        for (Iterator<ActivityTemplate> iter = list.iterator(); iter.hasNext();) {
            ActivityTemplate activityTemplate = iter.next();
            if (fixedRanking.contains(activityTemplate.getId())) {
                topSortList.add(activityTemplate);
                iter.remove();
            }
        }
        topSortList = topSortList.stream().sorted(
            Comparator.comparingInt(s -> {
                int index = fixedRanking.indexOf(s.getId());
                if (index != -1) {
                    return index;
                } else {
                    return fixedRanking.size() + 1;
                }
            })
        ).collect(Collectors.toList());
        returnList.addAll(topSortList);
        returnList.addAll(list);
        return returnList;
    }

    @Override
    public ActivityRecordBaseInfoVO getActivityHistoryRecordById(Long activityTemplateId) {
        LambdaQueryWrapper<ActivityTemplate> activityTemplateLambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getId, activityTemplateId);
        ActivityTemplate activityTemplate = activityTemplateMapper.selectOne(activityTemplateLambdaQueryWrapper);
        ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
        if (activityTemplate != null) {
            BeanUtils.copyProperties(activityTemplate, vo);
            vo.setActivityId(activityTemplate.getId());;
        }
        return vo;
    }

    @Override
    public List<ActivityRecordBaseInfoVO> getActivityRecordListByDoctorId(Long doctorId, Boolean historyFlag, String activityDiagnosisIds) {
        Integer agencyId = doctorFeignClient.getDoctorAgencyId(doctorId);
        if (null == historyFlag || historyFlag.equals(Boolean.FALSE)) {
            return getActivityRecordList(agencyId, activityDiagnosisIds);
        } else {
            return getActivityHistoryRecordList(doctorId, agencyId, activityDiagnosisIds);
        }
    }

    private List<ActivityRecordBaseInfoVO> getActivityHistoryRecordList(Long doctorId, Integer agencyId, String activityDiagnosisIds) {
        List<ActivityRecordBaseInfoVO> returnList = new ArrayList<>();
        if (agencyId == null) {
            return returnList;
        }
        List<Long> activityTemplateIdList = new ArrayList<>();
        if (null != activityDiagnosisIds && !Objects.equals("", activityDiagnosisIds)) {
            List<String> activityDiagnosisIdListStr = Arrays.stream(activityDiagnosisIds.split(",")).collect(Collectors.toList());
            List<Long> activityDiagnosisIdList = activityDiagnosisIdListStr.stream().map(Long::parseLong).collect(Collectors.toList());
            activityTemplateIdList = prescriptionRecomDiagnosisMapper.selectActivitayTemplateIdByDiagnosisList(activityDiagnosisIdList);
            if (CollUtil.isEmpty(activityTemplateIdList)) {
                return returnList;
            }
        }
        List<Long> activityGroupIdList = doctorFeignClient.queryGroupIdListByDoctorId(doctorId);
        if (CollUtil.isEmpty(activityGroupIdList)) {
            return returnList;
        }

        if (CollUtil.isEmpty(activityTemplateIdList)) {
            activityTemplateIdList = activityGroupIdList.stream().distinct().collect(Collectors.toList());
        } else {
            activityTemplateIdList = activityTemplateIdList.stream().filter(activityGroupIdList::contains).distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(activityTemplateIdList)) {
                return returnList;
            }
        }

        LambdaQueryWrapper<ActivityTemplate> activityTemplateLambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getAgencyId, agencyId)
                .in(CollUtil.isNotEmpty(activityTemplateIdList), ActivityTemplate::getId, activityTemplateIdList)
                .orderByAsc(ActivityTemplate::getBeginTime);
        List<ActivityTemplate> list = activityTemplateMapper.selectList(activityTemplateLambdaQueryWrapper);
        Date current = DateUtil.getCurrentDate();
        list.forEach(l -> {
            if (Objects.equals(l.getTemplateStatus(), 1)) {
                ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
                BeanUtils.copyProperties(l, vo);
                vo.setActivityId(l.getId());
                vo.setActivityStatus(ActivityStatusEnum.OFF.getStatus());
                returnList.add(vo);
            } else if (current.after(l.getEndTime())) {
                ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
                BeanUtils.copyProperties(l, vo);
                vo.setActivityId(l.getId());
                vo.setActivityStatus(ActivityStatusEnum.FINISHED.getStatus());
                returnList.add(vo);
            }
        });
        return returnList;
    }

    @Override
    public Map<Long, ActivityRecordBaseInfoVO> getActivityRecordMapByRecomIdSet(Set<Long> recomIdSet) {
        List<RecomAndActivityDTO> dtoList = activityTemplateRelationMapper.getActivityRecordListByRecomIdSet(recomIdSet);
        Map<Long, ActivityRecordBaseInfoVO> map = new HashMap<>();
        if (CollUtil.isNotEmpty(dtoList)) {
            dtoList.forEach(dto -> {
                ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
                BeanUtils.copyProperties(dto, vo);
                map.put(dto.getRecommendId(), vo);
            });
        }
        return map;
    }

    @Override
    public RecomAndActivityDTO getActivityRecordByRecomId(Long recomId) {
        return activityTemplateRelationMapper.getActivityRecordByRecomId(recomId);
    }

    @Override
    public ActivityGroupDetailVO getActivityGroupDetail(Long activityId, Long doctorId) {
        Ensure.that(activityId).isNotNull().orThrowParameterException("activityId不得为空");
        Ensure.that(doctorId).isNotNull().orThrowParameterException("doctorId不得为空");
        ActivityTemplate activityTemplate = getActivityTemplateById(activityId);
        ActivityGroupDetailVO vo = new ActivityGroupDetailVO();
        if (null != activityTemplate) {
            BeanUtils.copyProperties(activityTemplate, vo);
            vo.setActivityId(activityTemplate.getId());
            // 获取组内患者信息
            List<GroupPatientVO> patientList = doctorFeignClient.queryGroupListByActivityIdAndDoctorId(activityId, doctorId);
            vo.setPatientList(patientList);
        }
        return vo;
    }

    /**
     * 根据id获取有效的临观活动模板
     * @param activityId
     * @return
     */
    private ActivityTemplate getActivityTemplateById(Long activityId) {
        Date now = new Date();
        LambdaQueryWrapper<ActivityTemplate> activityTemplateLambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getId, activityId)
                .eq(ActivityTemplate::getTemplateStatus, ActivityTemplateConstant.COMMON_TEMPLATE_STATUS)
                .le(ActivityTemplate::getBeginTime, now)
                .ge(ActivityTemplate::getEndTime, now);
        return activityTemplateMapper.selectOne(activityTemplateLambdaQueryWrapper);
    }

    @Override
    public List<Long> getPatientsActivityFollowUp(Long activityId, Long ucDoctorId, List<Long> ucPatientIdList) {
        List<Long> haveFollowUpUcPatientIdList = new ArrayList<>();
        List<String> serialNumberList = activityRecordMapper.getSerialNumberListByActivityId(activityId, ucDoctorId, ucPatientIdList);
        if (CollUtil.isNotEmpty(serialNumberList)) {
            // todo 后面改成remoteApi调用
            CommonResponse<List<Long>> response = followFeignClient.getFollowingSerialNumberUcPatientIdList(serialNumberList);
            if (response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                haveFollowUpUcPatientIdList = response.getData();
            }
        }
        return haveFollowUpUcPatientIdList;
    }

    @Override
    public String getActivityGroupNameById(Long activityId) {
        ActivityTemplate activityTemplate = activityTemplateMapper.selectById(activityId);
        return activityTemplate.getActivityGroupName();
    }

    @Override
    public List<ActivityRecordBaseInfoVO> getActivityGroupNameListByIdList(List<Long> activityIdList) {
        LambdaQueryWrapper<ActivityTemplate> queryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .in(ActivityTemplate::getId, activityIdList);
        List<ActivityTemplate> activityTemplateList = activityTemplateMapper.selectList(queryWrapper);
        List<ActivityRecordBaseInfoVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(activityTemplateList)) {
            list = activityTemplateList.stream().map(activityTemplate -> {
                ActivityRecordBaseInfoVO vo = new ActivityRecordBaseInfoVO();
                BeanUtils.copyProperties(activityTemplate, vo);
                vo.setActivityId(activityTemplate.getId());
                return vo;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public String getPatientJoinActGroupRelavantRecom(Long activityId, Long patientId, Long doctorId) {
        return activityRecordMapper.getSerialNumberByActivityIdAndPatientIdAndDoctorId(activityId, doctorId, patientId);
    }

    @Override
    public List<PatientActGroupRelavantRecomInfoVO> getPatientActGroupRelavantRecomList(Long activityId, List<Long> patientIdList, Long doctorId) {
        return activityRecordMapper.getSerialNumberListByActivityIdAndPatientIdsAndDoctorId(activityId, patientIdList, doctorId);
    }

    @Override
    public PageResult<ActivityTemplateListVO> activityTemplateList(ActivityTemplateListDTO dto) {
        // 根据serialNumber查询templateId
        List<ActivityRecord> list = this.list(Wrappers.<ActivityRecord>lambdaQuery()
                .in(ActivityRecord::getSerialNumber, dto.getSerialNumbers()).select(ActivityRecord::getActivityTemplateId));
        if (CollectionUtils.isEmpty(list)) {
            return new PageResult<>(new ArrayList<>(), 0, dto.getPageSize(), dto.getPageNo());
        }

        // 分页查询模板 组装其他参数
        Map<Long, Long> templateIdToCountMap = list.stream().collect(Collectors.groupingBy(ActivityRecord::getActivityTemplateId, Collectors.counting()));
        Integer pageSize = dto.getPageSize();
        Integer pageNo = dto.getPageNo();
        Page<ActivityTemplate> pageQuery = new Page<>(pageNo, pageSize);
        Page<ActivityTemplate> page = activityTemplateMapper.selectPage(pageQuery, Wrappers.<ActivityTemplate>lambdaQuery()
                .in(ActivityTemplate::getId, templateIdToCountMap.keySet()).orderByDesc(ActivityTemplate::getId));
        List<ActivityTemplateListVO> vos = new ArrayList<>();
        for (ActivityTemplate record : page.getRecords()) {
            ActivityTemplateListVO vo = new ActivityTemplateListVO();
            vo.setFollowupType(Constants.STATUS_YES)
                    .setActivityTemplateId(record.getId())
                    .setActivityTemplateName(record.getActivityGroupName())
                    .setTotalCount(templateIdToCountMap.get(record.getId()));
            vos.add(vo);
        }
        return new PageResult<>(vos, (int) page.getTotal(), dto.getPageSize(), dto.getPageNo());
    }

    @Override
    public List<ActivityTemplateInfoVO> getActivityTemplateInfo(List<String> serialNumbers) {
        List<ActivityRecord> records = this.list(Wrappers.<ActivityRecord>lambdaQuery()
                .in(ActivityRecord::getSerialNumber, serialNumbers)
                .select(ActivityRecord::getId, ActivityRecord::getActivityTemplateId, ActivityRecord::getSerialNumber));
        if (CollectionUtils.isEmpty(records)) {
            return emptyActivityTemplateInfoVO(serialNumbers);
        }
        List<Long> activityTemplateIds = records.stream().map(ActivityRecord::getActivityTemplateId).collect(Collectors.toList());
        List<ActivityTemplate> activityTemplates = activityTemplateMapper.selectBatchIds(activityTemplateIds);
        if (CollectionUtils.isEmpty(activityTemplates)) {
            return emptyActivityTemplateInfoVO(serialNumbers);
        }
        Map<Long, List<ActivityTemplate>> activityTemplateIdMap = activityTemplates.stream().collect(Collectors.groupingBy(ActivityTemplate::getId));
        Map<String, List<ActivityRecord>> map = records.stream().collect(Collectors.groupingBy(ActivityRecord::getSerialNumber));
        List<ActivityTemplateInfoVO> vos = new ArrayList<>();
        for (String serialNumber : serialNumbers) {
            ActivityTemplateInfoVO vo = new ActivityTemplateInfoVO().setSerialNumber(serialNumber);
            List<ActivityRecord> activityRecords = map.get(serialNumber);
            if (CollUtil.isNotEmpty(activityRecords)) {
                Long activityTemplateId = activityRecords.get(0).getActivityTemplateId();
                List<ActivityTemplate> templates = activityTemplateIdMap.get(activityTemplateId);
                if (CollUtil.isNotEmpty(templates)) {
                    ActivityTemplate activityTemplate = templates.get(0);
                    vo.setActivityTemplateId(activityTemplate.getId())
                            .setActivityTemplateName(activityTemplate.getActivityTemplateName())
                            .setActivityPlanName(activityTemplate.getActivityPlanName())
                            .setActivityGroupName(activityTemplate.getActivityGroupName());
                }
            }
            vos.add(vo);
        }
        return vos;
    }

    @Override
    public ActivityRecordBaseInfoVO getActivityGroupDetailById(Long activityId) {
        Ensure.that(activityId).isNotNull().orThrowParameterException("activityId不得为空");
        ActivityRecordBaseInfoVO vo = getActivityHistoryRecordById(activityId);
        vo.setBeginTimeStr(DateTimeUtil.dateConvertToStr(vo.getBeginTime()));
        vo.setEndTimeStr(DateTimeUtil.dateConvertToStr(vo.getEndTime()));
        return vo;
    }

    private List<ActivityTemplateInfoVO> emptyActivityTemplateInfoVO(List<String> serialNumbers) {
        List<ActivityTemplateInfoVO> vos = new ArrayList<>();
        for (String serialNumber : serialNumbers) {
            ActivityTemplateInfoVO vo = new ActivityTemplateInfoVO();
            vo.setSerialNumber(serialNumber);
            vos.add(vo);
        }
        return vos;
    }

}