package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.model.request.schedule.AddPointsByRecommendRequest;
import com.drstrong.health.assistant.remote.api.schedule.ScheduleServiceApi;
import com.drstrong.health.assistant.remote.api.work.WorkPointsRemoteApi;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.dto.prescription.OfflinePrescriptionTimeDTO;
import com.drstrong.health.common.dto.survey.PictureSurveySendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PresOfflineObservationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.FileUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowUpCheckNewDTO;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanBySerialNumsDTO;
import com.drstrong.health.followup.remote.domain.vo.CheckNewFollowUpCard;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.followup.remote.domain.vo.FollowupPlanBySerialNumsVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductRemoteFacade;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.OfflineCaseDetailVO;
import com.naiterui.ehp.bs.recommend.dao.IDrStandardDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineListDaDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.enums.HealthArchivesConstants;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomOfflineMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IFollowFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.IPatientFeignClientPlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationPlanVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisDTO;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.ActivityInfoVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.InitUploadOfflinePresVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailImlVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineListDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineSimpleVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * <p>
 * 线下处方表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Service
@Slf4j
public class DrMedicationRecomOfflineServiceImpl extends ServiceImpl<DrMedicationRecomOfflineMapper
        , DrMedicationRecomOffline> implements IDrMedicationRecomOfflineService {

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @Autowired
    private ProductRemoteFacade productRemoteFacade;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IDrStandardDiagnosisDao standardDiagnosisDao;

    @Autowired
    private IActivityPresRelationService activityPresRelationService;

    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private IPrescriptionFileService prescriptionFileService;

    @Autowired
    private IDrMedicationRecomDetailService medicationRecomDetailService;

    @Autowired
    private IDrMedicationRecomDiagnosisService medicationRecomDiagnosisService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private WorkPointsRemoteApi workPointsRemoteApi;

    @Value("${file.pre.fix}")
    private String filePrefix;

    @Value(value = "${bs.recommend.rocketmq.topic.topId_doctor_assistant_work_order}")
    private String TOPID_DOCTOR_ASSISTANT_WORK_ORDER;

    @Value(value = "${bs.recommend.rocketmq.tag.tagId_work_order_generate}")
    private String TAGID_WORK_ORDER_GENERATE;

    @Value(value = "${bs.recommend.rocketmq.tag.tagId_work_order_expire}")
    private String TAGID_WORK_ORDER_EXPIRE;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private IFollowFeignClient followFeignClient;

    @Autowired
    private ScheduleServiceApi scheduleServiceApi;

    @Autowired
    private DhDoctorHelperFacade dhDoctorHelperFacade;

    @Autowired
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Override
    public DrMedicationRecomOffline getPresBySerialNumber(String serialNumber) {
        AssertUtils.notTrue(StringUtils.isEmpty(serialNumber), "处方笺编号不能为空");
        return this.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getSerialNumber, serialNumber));
    }

    @Override
    public CommonResponse<PresOfflineDetailDalVO> offlineDetail(String serialNumber) {
        DrMedicationRecomOffline offline = this.getPresBySerialNumber(serialNumber);
        AssertUtils.notNull(offline, "处方不存在");
        CommonResponse<PresOfflineDetailDalVO> presOfflineResponse = prescriptionOfflineDetailDa(offline.getId());
        return presOfflineResponse;
    }

    @Override
    public CommonResponse<PresOfflineSimpleVO> offlineSimpleBySerial(String serialNumber) {
        DrMedicationRecomOffline offline = this.getPresBySerialNumber(serialNumber);
        AssertUtils.notNull(offline, "处方不存在");
        PresOfflineSimpleVO simpleVO = BeanMapper.map(offline, PresOfflineSimpleVO.class);
        simpleVO.setPrescriptionId(offline.getId());
        return CommonResponse.success(simpleVO);
    }

    /**
     * 线下处方处理诊断
     */
    public void fillDiagnosisByRecommendIdsAndType(List<OfflinePrescriptionVO> offlinePrescriptionVOList, int presType) {
        List<Long> idList = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getId).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(idList)) {
            List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnosisList = medicationRecomDiagnosisService.listByPresIdsAndType(idList, presType);
            Map<Long, List<String>> diagnosisMap = drMedicationRecomDiagnosisList.stream().collect(
                    Collectors.groupingBy(
                            DrMedicationRecomDiagnosis::getRecommendId,
                            Collectors.mapping((diagnosis)->{
                                StringBuilder stringBuilder = new StringBuilder(diagnosis.getName());
                                if(CharSequenceUtil.isNotEmpty(diagnosis.getRemark())){
                                    stringBuilder.append(SymbolEnum.CHINESE_SQUARE_BRACKETS_LEFT.getSymbol())
                                            .append(diagnosis.getRemark())
                                            .append(SymbolEnum.CHINESE_SQUARE_BRACKETS_RIGHT.getSymbol());
                                }
                                return stringBuilder.toString();
                            }, Collectors.toList())
                    ));
            for (OfflinePrescriptionVO offlinePrescriptionVO : offlinePrescriptionVOList) {
                Long id = offlinePrescriptionVO.getId();
                offlinePrescriptionVO.setDiagnosisList(diagnosisMap.get(id));
            }
        }
    }

    /**
     * 获取用户id-SimpleUcUserVO
     */
    public Map<Long, SimpleUcUserVO> getUserMapById(List<Long> userIdList) {
        userIdList = userIdList.stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(userIdList)) {
            Result<List<SimpleUcUserVO>> ucUserInfoByIdResult = ucUserFacade.getUcUserInfoByIds(userIdList);
            List<SimpleUcUserVO> simpleUcUserVOList = ucUserInfoByIdResult.getData();
            simpleUcUserVOList = Optional.ofNullable(simpleUcUserVOList).orElse(new ArrayList<>());
            return simpleUcUserVOList.stream().collect(
                    Collectors.toMap(SimpleUcUserVO::getId, simpleUcUserVO -> simpleUcUserVO, (v1, v2) -> v1)
            );
        } else {
            return new HashMap<>();
        }
    }

    /**
     * 线下处方处理上传人、医生、患者姓名
     */
    public void fillCreatedNameByCreatedBy(List<OfflinePrescriptionVO> offlinePrescriptionVOList) {
        List<Long> userIdList = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getCreatedBy).distinct().collect(Collectors.toList());
        List<Long> ucDoctorIdList = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getUcDoctorId).collect(Collectors.toList());
        List<Long> patientIdList = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getPatientId).distinct().collect(Collectors.toList());
        userIdList.addAll(ucDoctorIdList);
        userIdList = userIdList.stream().distinct().collect(Collectors.toList());

        List<PatientVO> patientVOList = new ArrayList<>();
        Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(patientIdList);
        if (listResult != null && CollUtil.isNotEmpty(listResult.getData())) {
            patientVOList = listResult.getData();
        }
        Map<Long, PatientVO> patientVOMap = patientVOList.stream().collect(Collectors.toMap(PatientVO::getId, x -> x));

        List<DoctorVO> doctorVoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(ucDoctorIdList)) {
            doctorVoList = doctorFacade.selectByUcUserIds(ucDoctorIdList).getData();
        }
        Map<Long, DoctorVO> ucDoctorVOMap = doctorVoList.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, x -> x));

        if (CollUtil.isNotEmpty(userIdList)) {
            Map<Long, SimpleUcUserVO> nameMap = this.getUserMapById(userIdList);
            for (OfflinePrescriptionVO offlinePrescriptionVO : offlinePrescriptionVOList) {
                if (AccountTypeEnum.isDoctorHelper(offlinePrescriptionVO.getUploadType())) {
                    //辅助账号
                    Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryByUcUserId(offlinePrescriptionVO.getCreatedBy());
                    offlinePrescriptionVO.setCreatedName(Objects.nonNull(doctorHelperInfoVOResult) ? doctorHelperInfoVOResult.getData().getRealName() : offlinePrescriptionVO.getCreatedBy().toString());
                    continue;
                }
                //上传人姓名
                Long createdBy = offlinePrescriptionVO.getCreatedBy();
                if (createdBy != null) {
                    SimpleUcUserVO simpleUcUserVO = Optional.ofNullable(nameMap.get(createdBy))
                            .orElse(new SimpleUcUserVO());
                    String nickname = simpleUcUserVO.getNickname();
                    String realName = simpleUcUserVO.getRealName();
                    String name = StringUtils.isEmpty(realName) ? nickname : realName;
                    if (CharSequenceUtil.isEmpty(name)) {
                        name = String.valueOf(simpleUcUserVO.getId());
                    }
                    offlinePrescriptionVO.setCreatedName(name);
                }
                //医生姓名
                final Long ucDoctorId = offlinePrescriptionVO.getUcDoctorId();
                String doctorName = Optional.ofNullable(ucDoctorVOMap.get(ucDoctorId))
                        .map(x -> CharSequenceUtil.isNotBlank(x.getName()) ? x.getName() : AccountTypeEnum.DOCTOR.getDescription() + x.getUcUserId())
                        .orElse("");
                offlinePrescriptionVO.setDoctorName(doctorName);
                //患者姓名
                final Long patientId = offlinePrescriptionVO.getPatientId();
                String patientName = Optional.ofNullable(patientVOMap.get(patientId))
                        .map(x -> CharSequenceUtil.isNotBlank(x.getName()) ? x.getName() : x.getNickName())
                        .orElse("");
                offlinePrescriptionVO.setPatientName(patientName);
            }
        }
    }

    /**
     * 线下处方处理药品
     */
    public void fillMedicationByRecommendIds(List<OfflinePrescriptionVO> offlinePrescriptionVOList) {
        List<Long> recommendIdList = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getId).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(recommendIdList)) {
            //批量查询详情表得到药品名
            List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailService.getSpuNamesByPresIdAndType(recommendIdList, PrescriptionConstant.PRES_OFFLINE);
            Map<Long, List<MedicationRecomDetail>> recommendIdMap = medicationRecomDetailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId, Collectors.toList()));
            //线下处方不区分中西药
            offlinePrescriptionVOList.forEach(offlinePrescriptionVO -> {
                List<MedicationRecomDetail> medicationRecomDetails = recommendIdMap.get(offlinePrescriptionVO.getId());
                if (CollUtil.isNotEmpty(medicationRecomDetails)) {
                    List<MedicationPlanVO.OfflineMedicine> offlineMedicines = JSON.parseArray(JSON.toJSONString(medicationRecomDetails), MedicationPlanVO.OfflineMedicine.class);
                    offlinePrescriptionVO.setOfflineMedicineList(offlineMedicines);
                }
            });
        }
    }
    /**
     * 日期处理
     */
    public void fillPresTimeHandle(List<OfflinePrescriptionVO> offlinePrescriptionVOList) {
        if (CollUtil.isNotEmpty(offlinePrescriptionVOList)) {
            offlinePrescriptionVOList.forEach(pres -> {
                if(ObjectUtil.equals(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.PRES_INIT_TIME, DateUtil.formatDate(pres.getAssertCureTime(), DateUtil.DATE_TIME_FORMAT))){
                    pres.setAssertCureTime(null);
                }
            });
        }
    }

    /**
     * 查询新老疗效跟踪
     */
    public void checkNewFollowUp(List<OfflinePrescriptionVO> offlinePrescriptionVOList) {
        if (CollUtil.isNotEmpty(offlinePrescriptionVOList)) {
            offlinePrescriptionVOList.forEach(pres -> {
                FollowUpCheckNewDTO followUpCheckNewDTO = new FollowUpCheckNewDTO();
                followUpCheckNewDTO.setSerialNumber(pres.getSerialNumber());
                CommonResponse<CheckNewFollowUpCard> checkNewFollowUp = followFeignClient.checkNewFollowUp(followUpCheckNewDTO);
                if (checkNewFollowUp.isSuccess() && Objects.nonNull(checkNewFollowUp.getData())) {
                    pres.setIfNew(Objects.isNull(checkNewFollowUp.getData().getIfNew()) ? null : checkNewFollowUp.getData().getIfNew());
                    pres.setMedicationScheduleId(Objects.isNull(checkNewFollowUp.getData().getMedicationScheduleId()) ? null : checkNewFollowUp.getData().getMedicationScheduleId());
                }

            });
        }
    }


    @Override
    public PageVO<OfflinePrescriptionVO> getOfflinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        //查询线下处方
        AssertUtils.isTrue(prescriptionDTO != null && prescriptionDTO.getUcPatientId() != null,ResultStatus.PARAM_ERROR.getMessage());
        //校验参数
        prescriptionDTO.checkUserAndUserType();

        Integer role = prescriptionDTO.getRole();
        Page<OfflinePrescriptionVO> page = new Page<>(pageParamVO.getPage(), pageParamVO.getNum());
        IPage<OfflinePrescriptionVO> pageList = baseMapper.getOfflinePrescriptionList(page, prescriptionDTO, role);
        List<OfflinePrescriptionVO> offlinePrescriptionVOList = pageList.getRecords();
        if (CollectionUtils.isNotEmpty(offlinePrescriptionVOList)) {
            //查询诊断并处理
            this.fillDiagnosisByRecommendIdsAndType(offlinePrescriptionVOList, PrescriptionConstant.PRES_OFFLINE);
            //查询姓名并处理
            this.fillCreatedNameByCreatedBy(offlinePrescriptionVOList);
            //查询药品并处理
            this.fillMedicationByRecommendIds(offlinePrescriptionVOList);
            //日期处理
            this.fillPresTimeHandle(offlinePrescriptionVOList);

            // 处理关联随访计划IDS
            handleFollowupPlanIds(offlinePrescriptionVOList);

            // 处理新疗效跟踪数据
            this.checkNewFollowUp(offlinePrescriptionVOList);
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = offlinePrescriptionVOList.stream().map(OfflinePrescriptionVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        offlinePrescriptionVOList.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return PageVO.newBuilder()
                .totalCount((int) pageList.getTotal())
                .pageNo(pageParamVO.getPage())
                .pageSize(pageParamVO.getNum())
                .result(offlinePrescriptionVOList)
                .build();
    }

    private void handleFollowupPlanIds(List<OfflinePrescriptionVO> offlinePrescriptionVOList) {
        // 设置关联随访ID
        List<String> serialNums = offlinePrescriptionVOList.stream().filter(i -> StrUtil.isNotEmpty(i.getSerialNumber()))
                .map(OfflinePrescriptionVO::getSerialNumber).collect(Collectors.toList());
        FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNums);
        CommonResponse<List<FollowupPlanBySerialNumsVO>> commonResponse = followupServiceApi.getPlanIdsBySerialNumbers(dto);
        log.info("调用随访服务根据处方笺编号查询随访计划ID，入参dto={}, response={}", dto, commonResponse);
        if (commonResponse.isSuccess() && CollectionUtil.isNotEmpty(commonResponse.getData())) {
            Map<String, FollowupPlanBySerialNumsVO> numsVOMap = commonResponse.getData().stream().collect(toMap(FollowupPlanBySerialNumsVO::getSerialNumber, j -> j));
            for (OfflinePrescriptionVO offlinePrescriptionVO : offlinePrescriptionVOList) {
                if (numsVOMap.get(offlinePrescriptionVO.getSerialNumber()) != null
                        && CollectionUtil.isNotEmpty(numsVOMap.get(offlinePrescriptionVO.getSerialNumber()).getFollowupPlanIds())) {
                    offlinePrescriptionVO.setFollowupPlanIds(numsVOMap.get(offlinePrescriptionVO.getSerialNumber()).getFollowupPlanIds());
                    offlinePrescriptionVO.setDaPlanId(numsVOMap.get(offlinePrescriptionVO.getSerialNumber()).getFollowupPlanIds().get(0));
                }
            }
        }
    }

    @Override
    public List<String> getSnByTime(LocalDateTime timeFrom , LocalDateTime timeTo,Long ucPatientId,Long businessId , Integer uploadType){
        //查询线下处方
        return baseMapper.getSnByTime(timeFrom,timeTo,ucPatientId,businessId,uploadType);
    }

    /**
     * 通过SN查询用药时间
     * @param snList 线下处方编号
     * @return 用药时间
     */
    @Override
    public List<OfflinePrescriptionTimeDTO> getOfflinePrescriptionTimeDTOBySn(Collection<String> snList){
        Assert.isTrue(CollectionUtils.isNotEmpty(snList),ResultStatus.PARAM_ERROR.getMessage());
        return baseMapper.getOfflinePrescriptionTimeDTOBySn(snList);
    }




    /**
     * 通过处方笺或处方编号获取线下处方
     * 优先通过处方笺
     * */
    public DrMedicationRecomOffline getByRecommendIdOrSerialNumber(String serialNumber, Long prescriptionOfflineId){
        DrMedicationRecomOffline offline = null;
        if (CharSequenceUtil.isNotEmpty(serialNumber)) {
            offline = this.getPresBySerialNumber(serialNumber);
        } else if (prescriptionOfflineId != null) {
            offline = this.getById(prescriptionOfflineId);
        }
        return offline;
    }

    @Override
    public OfflinePrescriptionDetailVO getOfflinePrescriptionDetail(String serialNumber, Long prescriptionOfflineId, Integer verificationIdentity) {
        Ensure.that(CharSequenceUtil.isNotEmpty(serialNumber) || prescriptionOfflineId != null).isTrue()
                .orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //获取线下处方
        DrMedicationRecomOffline offline = this.getByRecommendIdOrSerialNumber(serialNumber, prescriptionOfflineId);
        AssertUtils.notNull(offline,BusinessExceptionEnum.NONE_OFFLINE_PRESCRIPTION.getValue());
        //线下处方权限检查,权限字段非空，且为 0 时 无权查看
        Integer role = UserUtil.getRole();
        //分享病历 销售可查看
        if (!YesNoEnum.isYes(verificationIdentity)) {
            offline.setAssistPermission(YesNoEnum.YES.getValue());
        }
        offline.checkAuthority(role);

        Long presOfflineId = offline.getId();
        //获取老的线下处方详情
        PresOfflineDetailDalVO vo = this.getAllPresOfflineDetail(presOfflineId);
        AssertUtils.notNull(vo,BusinessExceptionEnum.NONE_OFFLINE_PRESCRIPTION.getValue());
        OfflinePrescriptionDetailVO offlinePrescriptionDetailVO = BeanMapper.map(vo, OfflinePrescriptionDetailVO.class);

        //新增字段赋值
        this.fillOfflinePrescriptionDetailVONewFields(offline, offlinePrescriptionDetailVO);
        //编辑权限
        if (offlinePrescriptionDetailVO != null) {
            Long userId = UserUtil.getUserId();
            offlinePrescriptionDetailVO.checkAudit(userId, role);
        }
        // 设置关联随访ID
        List<String> serialNums = Collections.singletonList(offlinePrescriptionDetailVO.getSerialNumber());
        FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNums);
        CommonResponse<List<FollowupPlanBySerialNumsVO>> commonResponse = followupServiceApi.getPlanIdsBySerialNumbers(dto);
        log.info("调用随访服务根据处方笺编号查询随访计划ID，入参dto={}, response={}", dto, commonResponse);
        if (commonResponse.isSuccess() && CollectionUtil.isNotEmpty(commonResponse.getData())
                && CollectionUtil.isNotEmpty(commonResponse.getData().get(0).getFollowupPlanIds())) {
            offlinePrescriptionDetailVO.setFollowupPlanIds(commonResponse.getData().get(0).getFollowupPlanIds());
            offlinePrescriptionDetailVO.setFollowUpPlanId(commonResponse.getData().get(0).getFollowupPlanIds().get(0));
        }

        // 处理就诊人
        if (offlinePrescriptionDetailVO.getPatientProfileCommonVO() == null) {
            offlinePrescriptionDetailVO.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(offline.getUcPatientId(), offline.getPatientProfileId(), null));
        }

        return offlinePrescriptionDetailVO;
    }


    /**
     * 填充线下处方新增字段
     * */
    public void fillOfflinePrescriptionDetailVONewFields(DrMedicationRecomOffline offline, OfflinePrescriptionDetailVO offlinePrescriptionDetailVO) {
        if (offline != null && offlinePrescriptionDetailVO != null) {
            //设置用户相关属性
            ArrayList<Long> idList = new ArrayList<>();
            idList.add(offline.getCreatedBy());
            idList.add(offline.getUcPatientId());
            idList.add(offline.getUcDoctorId());
            Map<Long, SimpleUcUserVO> userMap = this.getUserMapById(idList);
            //上传姓名
            SimpleUcUserVO createUser = Optional.ofNullable(userMap.get(offline.getCreatedBy())).orElse(new SimpleUcUserVO());
            //患者信息
            Result<PatientVO> patientVOResult = patientFacade.selectById(offlinePrescriptionDetailVO.getPatientId());
            PatientVO patient = patientVOResult.getData();
            AssertUtils.isTrue(patient != null,BusinessExceptionEnum.NONE_PATIENT_INFORMATION.getValue());
            //获取线下病历
            OfflineCaseDetailVO offlineCaseDetail = null;
            if (CharSequenceUtil.isNotEmpty(offline.getOfflineCaseId())) {
                offlineCaseDetail = emrFeignClient.getOfflineCaseDetail(offline.getOfflineCaseId());
            }else{
                offlineCaseDetail = new OfflineCaseDetailVO();
                //医生信息
                DoctorVO doctorVO = doctorFacade.selectByUcUserId(offline.getUcDoctorId()).getData();
                doctorVO = Optional.ofNullable(doctorVO).orElse(new DoctorVO());
                //线下处方关联,线下处方就诊时间没有存sql中
                ActivityPresRelation relationByPresIdAndType = activityPresRelationService.getRelationByPresIdAndType(offline.getId(), PrescriptionConstant.PRES_OFFLINE);
                relationByPresIdAndType = Optional.ofNullable(relationByPresIdAndType).orElse(new ActivityPresRelation());
                //医生姓名
                SimpleUcUserVO doctorUser = Optional.ofNullable(userMap.get(offline.getUcDoctorId())).orElse(new SimpleUcUserVO());
                //赋值
                offlineCaseDetail.setOfflineHospital(doctorVO.getHospitalName());
                offlineCaseDetail.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
                offlineCaseDetail.setOfflineDepartment(doctorVO.getDepartmentName());
                offlineCaseDetail.setUcDoctorId(offline.getUcDoctorId());
                offlineCaseDetail.setDoctorId(offline.getDoctorId());
                offlineCaseDetail.setOfflineDoctor(CharSequenceUtil.isNotEmpty(doctorUser.getRealName()) ? doctorUser.getRealName() : doctorUser.getNickname());
                offlineCaseDetail.setIsFollowup(relationByPresIdAndType.getActivityFlag());
            }
            //填充线下处方新增字段
            offlinePrescriptionDetailVO.fillCreateUserBySimpleUcUserVO(createUser)
                    .fillPatientByPatientVO(patient)
                    .fillOfflineByDrMedicationRecomOffline(offline)
                    .fillOfflineCaseDetailByOfflineCaseDetailVO(offlineCaseDetail);

            /**
             * 特殊处理：由于辅助账号未在用户中心保存name数据，因此查询dh_doctor_helper获取name信息
             */
            if (offlineCaseDetail.getOperateType() == 10) {
                Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryByUcUserId(createUser.getId());
                offlinePrescriptionDetailVO.setUploader(Objects.nonNull(doctorHelperInfoVOResult) ? doctorHelperInfoVOResult.getData().getRealName() : offlinePrescriptionDetailVO.getUploader());
            }

            //临观增加观察量表和观察检查单
            if(YesNoEnum.isYes(offlineCaseDetail.getIsFollowup())){
                //线下量表数量
                Integer surveyCount = doctorFeignClient.getSurveyCount(offline.getId(), YesNoEnum.YES.getValue());
                log.info("活动处方量表数量：{}", surveyCount);
                offlinePrescriptionDetailVO.setObserveScale(surveyCount > 0 ? 1 : 0)
                        .setObserveCheckList(emrFeignClient.getCheckListIfUpload(offline.getSerialNumber()));
            }

            //判定治疗信息
            this.buildAssertCureInfo(offlinePrescriptionDetailVO);
        }
    }

    private void buildAssertCureInfo(OfflinePrescriptionDetailVO offlinePrescriptionDetailVO){
        ActivityRecord activityRecord = activityService.getOne(Wrappers.<ActivityRecord>lambdaQuery()
                .eq(ActivityRecord::getRecommendId, offlinePrescriptionDetailVO.getPrescriptionId())
                .eq(ActivityRecord::getActivityType, PrescriptionConstant.PRES_OFFLINE));
        if(null != activityRecord){
            offlinePrescriptionDetailVO.setCureStatus(activityRecord.getCureStatus());
            if(!ObjectUtil.equals(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.PRES_INIT_TIME, DateUtil.formatDate(activityRecord.getAssertCureTime(), DateUtil.DATE_TIME_FORMAT))){
                offlinePrescriptionDetailVO.setAssertCureTime(activityRecord.getAssertCureTime());
            }
            if(null != activityRecord.getAssertCureBy()){
                Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(activityRecord.getAssertCureBy());
                offlinePrescriptionDetailVO.setAssertCureName(Optional.ofNullable(daDoctorAssistantVOResult.getData()).map(d -> d.getRealName()).orElse(StringUtils.EMPTY));
            }
        } else {
            offlinePrescriptionDetailVO.setCureStatus(PresCureStatusEnum.WAIT_ASSERT.getCode());
        }
    }

    @Override
    public CommonResponse<InitUploadOfflinePresVO> prescriptionOfflineInitUpload(Long patientId) {
        // 校验身份
        Long ucDoctorId = UserUtils.checkRole(AccountTypeEnum.DOCTOR);

        // 查询患者、医生信息
        Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(patientId, ucDoctorId, null, null));
        UserInfoVO userInfo = result.getData();
        AssertUtils.notNull(userInfo.getPatientId(), "未查询到当前患者信息");

        // 查询当前有效期内的线下活动模板信息
        List<ActivityTemplateBO> templateBOS = activityTemplateService.getValidActivityList(PrescriptionConstant.PRES_OFFLINE);

        // 组装返回结果
        InitUploadOfflinePresVO vo = new InitUploadOfflinePresVO();
        vo.setPatientId(userInfo.getPatientId()).setPatientName(userInfo.getPatientName())
                .setPatientPhone(userInfo.getPatientPhone()).setUcPatientId(userInfo.getUcPatientId())
                .setActivityTemplateInfos(templateBOS);
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<List<ActivityTemplateBO>> getActivityList() {
        return CommonResponse.success(activityTemplateService.getValidActivityList(PrescriptionConstant.PRES_OFFLINE));
    }

    @Override
    @Transactional
    public CommonResponse<Void> prescriptionOfflineSubmit(PresOfflineSubmitDTO presOfflineSubmitDTO) {
        // 校验身份
        Long ucDoctorId = UserUtils.checkRole(AccountTypeEnum.DOCTOR);

        // 防重复提交 同一个医生同一个患者 30秒内只能提交一次  redis版本过低 setIfAbsent不支持一起设置过期时间，只能分2步设置 升级版本后再考虑优化
        String key = RedisKeyGenerator.genRcomOfflineSubmitKey(ucDoctorId, presOfflineSubmitDTO.getPatientId());
        boolean existsKey = RedisUtils.existsKey(key);
        if (existsKey) {
            return CommonResponse.fail("正在处理中，请勿频繁提交");
        }
        RedisUtils.set(key, "1");
        RedisUtils.opsExpire(key, 30);

        // 全路径的url
        List<String> absolutePicUrls = presOfflineSubmitDTO.getPrescriptionPicUrls();

        // 同一个患者同一个处方药品和同一个购药时间只能参加一个临观活动
        checkRepeatSubmit(presOfflineSubmitDTO, ucDoctorId);

        // 校验参数合法性
        List<DrStandardDiagnosis> diagnoses = checkSubmitPresOfflineParam(presOfflineSubmitDTO);

        // 查询患者、医生信息
        Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(presOfflineSubmitDTO.getPatientId()
                , ucDoctorId, null, null));
        UserInfoVO userInfo = result.getData();
        AssertUtils.notNull(userInfo.getPatientId(), "未查询到当前患者信息");

        // 保存线下处方信息等一些列表 保存活动记录信息
        DrMedicationRecomOffline offline = buildAndSavePrescriptionOffline(presOfflineSubmitDTO, userInfo, diagnoses);

        // 记录处方快照  category 业务类型：1 处方 2 订单 3 线下处方开方时快照  4 线下处方结算时  5 线上处方结算时
        recomUtil.pushRecomDept(3, userInfo.getDoctorId(), offline.getSerialNumber(), offline.getId());

        // 发送im卡片消息
        sendPresOfflineObservationMessage(absolutePicUrls, userInfo, offline);

        // 触发工单
        sendDaCreateFollowUpPlanWorkOrder(offline, userInfo);
        sendConsultDoctorNotRecomExpireWorkOrder(userInfo);
        return CommonResponse.success();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<String> prescriptionOfflineRelation(PresOfflineSubmitDTO presOfflineSubmitDTO) {

        presOfflineSubmitDTO = this.prescriptionOfflineGetPresOfflineSubmitDTO(presOfflineSubmitDTO);

        return CommonResponse.success(presOfflineSubmitDTO.getSerialNumber());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PresOfflineSubmitDTO prescriptionOfflineGetPresOfflineSubmitDTO(PresOfflineSubmitDTO presOfflineSubmitDTO) {
        Long ucDoctorId = presOfflineSubmitDTO.getUcDoctorId();

        if (presOfflineSubmitDTO.getIsFollowup() == 1){
            // 同一个患者同一个处方药品和同一个购药时间只能参加一个临观活动
            checkRepeatSubmit(presOfflineSubmitDTO, ucDoctorId);

            // 校验参数合法性
            checkSubmitPresOfflineRelationCase(presOfflineSubmitDTO);
        }

        // 判断前端是否传递就诊人ID
        Patient patient = null;
        if (presOfflineSubmitDTO.getUcPatientId() == null) {
            patient = patientFeignClientPlus.getPatient(presOfflineSubmitDTO.getPatientId());
        }
        Long ucPatientId = presOfflineSubmitDTO.getUcPatientId() == null ? patient == null ? null : patient.getUcUserId() : presOfflineSubmitDTO.getUcPatientId();
        List<PatientProfileCommonVO> commonVOList = recomUtil.listPatientProfileCommonBatch(ucPatientId, null);
        PatientProfileCommonVO patientProfileCommonVO = recomUtil.getPatientProfileCommonVO(ucPatientId, presOfflineSubmitDTO.getPatientProfileId(), commonVOList);
        presOfflineSubmitDTO.setPatientProfileId(patientProfileCommonVO == null ? 0L : patientProfileCommonVO.getPatientProfileId());

        UserInfoVO userInfo = new UserInfoVO();
        BeanUtil.copyProperties(presOfflineSubmitDTO, userInfo);

        // 保存线下处方信息等一些列表 保存活动记录信息
        DrMedicationRecomOffline offline = buildAndSavePrescriptionOfflineRelationCase(presOfflineSubmitDTO, userInfo);

        // 记录处方快照  category 业务类型：1 处方 2 订单 3 线下处方开方时快照  4 线下处方结算时  5 线上处方结算时
        recomUtil.pushRecomDept(3, userInfo.getDoctorId(), offline.getSerialNumber(), offline.getId());

        // 不再发送 IM 消息
//        sendPresOfflineObservationMessage(absolutePicUrls, userInfo, offline);

        // 触发工单, 医助不可见时不发工单
        if (presOfflineSubmitDTO.getDoctorAssistantPermission() == 1){
            sendDaCreateFollowUpPlanWorkOrder(offline, userInfo);
        }

        log.info("线下处方回传结果：{}", presOfflineSubmitDTO);

        return presOfflineSubmitDTO;
    }

    @Override
    @Transactional
    public CommonResponse<Void> updateOfflinePrescription(PresOfflineSubmitDTO presOfflineSubmitDTO) throws BusinessException {
        this.emrUpdateOfflinePrescription(presOfflineSubmitDTO);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PresOfflineSubmitDTO emrUpdateOfflinePrescription(PresOfflineSubmitDTO presOfflineSubmitDTO) {
        LambdaQueryWrapper<DrMedicationRecomOffline> query = Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .eq(DrMedicationRecomOffline::getOfflineCaseId, presOfflineSubmitDTO.getOfflineCaseId());
        DrMedicationRecomOffline offline = this.getOne(query);
        AssertUtils.notNull(offline,"更新线下处方失败, caseId:" + presOfflineSubmitDTO.getOfflineCaseId() + "未查询到线下处方");

        UserInfoVO userInfo = new UserInfoVO();
        BeanUtil.copyProperties(presOfflineSubmitDTO, userInfo);
        if (presOfflineSubmitDTO.getDelFlag().equals(1)){
            log.info("删除线下处方，caseId：{}，线下处方id：{}", offline.getOfflineCaseId(), offline.getId());
            //删除处方药品
            //删除处方文件
            //删除诊断
            //删除检查单图片
            removePrescriptionOfflineRelationCase(offline.getId(), presOfflineSubmitDTO);
            //作废工单
            sendDaCreateFollowUpPlanExpireWorkOrder(offline, userInfo);

            //取消随访计划
            try {
                followFeignClient.offlinePresDeleteFollowupPlan(offline.getSerialNumber());
            } catch (Exception e) {
                log.error("取消随访计划异常 SerialNumber：{}", offline.getSerialNumber(), e);
            }
            //失效日程
            try {
                scheduleServiceApi.loseEfficacySchedule(1, offline.getId());
            } catch (Exception e) {
                log.error("失效日程异常 SerialNumber：{}", offline.getSerialNumber(), e);
            }
            presOfflineSubmitDTO.setId(offline.getId());
        }else {
            presOfflineSubmitDTO.setId(offline.getId());
            presOfflineSubmitDTO.setSerialNumber(offline.getSerialNumber());
            //医助权限更新时 作废工单
            if (offline.getDoctorAssistantPermission() == 1){
                if (presOfflineSubmitDTO.getDoctorAssistantPermission() == 0){
                    sendDaCreateFollowUpPlanExpireWorkOrder(offline, userInfo);
                }
            }
            presOfflineSubmitDTO.setSerialNumber(offline.getSerialNumber());

            //校验活动
            if (presOfflineSubmitDTO.getIsFollowup() == 1){
                // 同一个患者同一个处方药品和同一个购药时间只能参加一个临观活动
                checkRepeatSubmit(presOfflineSubmitDTO, offline.getUcDoctorId());
                // 校验参数合法性
                checkSubmitPresOfflineRelationCase(presOfflineSubmitDTO);
            }

            //更新线下处方信息
            updatePrescriptionOfflineRelationCase(presOfflineSubmitDTO, userInfo);
        }
        return presOfflineSubmitDTO;
    }

    /**
     * 根据患者id和医生id，获取最新的线下处方信息
     *
     * @param ucPatientId 账户中心的患者id
     * @param ucDoctorId  账户中心的医生id
     * @return 线下处方信息
     * @author liuqiuyi
     * @date 2022/6/17 15:20
     */
    @Override
    public DrMedicationRecomOffline getLastRecomByUcId(Long ucPatientId, Long ucDoctorId, Long patientProfileId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            log.info("invoke getLastRecomByUcId param is null!! ucPatientId={},ucDoctorId={}", ucPatientId, ucDoctorId);
            return null;
        }
        LambdaQueryWrapper<DrMedicationRecomOffline> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DrMedicationRecomOffline::getUcPatientId, ucPatientId)
                .eq(DrMedicationRecomOffline::getUcDoctorId, ucDoctorId)
                .eq(DrMedicationRecomOffline::getDeleteFlag, 0)
                .eq(patientProfileId != null, DrMedicationRecomOffline::getPatientProfileId, patientProfileId)
                .orderByDesc(DrMedicationRecomOffline::getId)
                .last("limit 1")
                .select(DrMedicationRecomOffline::getId, DrMedicationRecomOffline::getPurchaseTime, DrMedicationRecomOffline::getMedicineCycle,
                        DrMedicationRecomOffline::getUcPatientId, DrMedicationRecomOffline::getPatientProfileId);
        return getOne(queryWrapper);
    }

    @Override
    public DrMedicationRecomOffline getLastRecomByDoctorPatientId(Long doctorId, Long patientId) {
        LambdaQueryWrapper<DrMedicationRecomOffline> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DrMedicationRecomOffline::getDoctorId, doctorId)
                .eq(DrMedicationRecomOffline::getPatientId, patientId)
                .eq(DrMedicationRecomOffline::getDeleteFlag, 0)
                .eq(DrMedicationRecomOffline::getAssistPermission, YesNoEnum.YES.getValue())
                .orderByDesc(DrMedicationRecomOffline::getId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    private void checkRepeatSubmit(PresOfflineSubmitDTO presOfflineSubmitDTO, Long ucDoctorId) {
        log.info("校验已参加观察活动参数:{}", presOfflineSubmitDTO);
        List<DrMedicationRecomOffline> list = this.list(Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .eq(DrMedicationRecomOffline::getUcDoctorId, ucDoctorId)
                .eq(DrMedicationRecomOffline::getPatientId, presOfflineSubmitDTO.getPatientId())
                .eq(DrMedicationRecomOffline::getPurchaseTime, presOfflineSubmitDTO.getPurchaseTime())
                .ne(Objects.nonNull(presOfflineSubmitDTO.getId()), DrMedicationRecomOffline::getId, presOfflineSubmitDTO.getId()));
        if (CollectionUtils.isNotEmpty(list)) {
            List<Long> presIds = list.stream().map(DrMedicationRecomOffline::getId).collect(Collectors.toList());
            int count = medicationRecomDetailService.count(Wrappers.<MedicationRecomDetail>lambdaQuery()
                    .in(MedicationRecomDetail::getRecommendId, presIds)
                    .eq(MedicationRecomDetail::getPrescriptionType, PrescriptionConstant.PRES_OFFLINE)
                    .in(MedicationRecomDetail::getPid, presOfflineSubmitDTO.getSpuIds()));
            AssertUtils.notTrue(count > 0, "该线下处方已参加观察活动~ \r\n不可重复提交");
        }
    }

    private void sendPresOfflineObservationMessage(List<String> absolutePicUrls, UserInfoVO userInfo, DrMedicationRecomOffline offline) {
        // 设置基本信息
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setMsgType(MsgTypeEnum.PRES_OFFLINE_OBSERVATION.getBusinessType());
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setPatientId(userInfo.getUcPatientId());
        customMessageDTO.setDoctorId(userInfo.getUcDoctorId());
        customMessageDTO.setFrom(userInfo.getUcDoctorId().toString());
        customMessageDTO.setFromType(UserTypeEnum.DOCTOR);

        // 设置卡片内容信息
        PresOfflineObservationMessage message = new PresOfflineObservationMessage();
        // date类型直接转string 会变成long类型。。。toString处理一下
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        message.setCreatedAt(sdf.format(offline.getCreatedAt()));
        log.info("offline.getCreatedAt()={}, stringDate={}", offline.getCreatedAt(), message.getCreatedAt());
        message.setPrescriptionOfflineId(offline.getId());
        message.setSerialNumber(offline.getSerialNumber());
        // 发送卡片消息时需要用全路径。。。历史消息返回拼接的方式不好
        message.setPrescriptionPicUrls(JSONObject.toJSONString(absolutePicUrls));

        String messageString = JSONObject.toJSONString(message);
        Map map = JSONObject.parseObject(messageString, Map.class);
        customMessageDTO.setData(map);
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
        if (response.isSuccess()) {
            log.info("发送im线下卡片观察成功，msgId={}", response.getData() != null ? response.getData().getMsgId() : null);
        } else {
            log.error("发送im线下卡片观察失败，msg={}", response.getMsg());
            AssertUtils.notTrue(true, "发送卡片观察消息失败");
        }
    }

    private void sendDaCreateFollowUpPlanWorkOrder(DrMedicationRecomOffline offline, UserInfoVO userInfo) {
        if(!checkActivityFlag(offline.getSerialNumber())){
            return;
        }
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder()
                .eventId(EventIdConstant.OFFLINE_PRESCRIPTION)
                .businessId(offline.getSerialNumber()).build();
        workOrderMqMsg.setDoctorId(userInfo.getDoctorId());
        workOrderMqMsg.setPatientId(userInfo.getPatientId());
        mqMessageHandler.sendDelyMsg(TOPID_DOCTOR_ASSISTANT_WORK_ORDER, TAGID_WORK_ORDER_GENERATE, 0, workOrderMqMsg);
        log.info("线下处方已上传，待生成随访计划工单：{}", workOrderMqMsg);
    }

    private void sendDaCreateFollowUpPlanExpireWorkOrder(DrMedicationRecomOffline offline, UserInfoVO userInfo) {
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder()
                .eventId(EventIdConstant.OFFLINE_PRESCRIPTION)
                .businessId(offline.getSerialNumber()).build();
        workOrderMqMsg.setDoctorId(userInfo.getDoctorId());
        workOrderMqMsg.setPatientId(userInfo.getPatientId());
        mqMessageHandler.sendDelyMsg(TOPID_DOCTOR_ASSISTANT_WORK_ORDER, TAGID_WORK_ORDER_EXPIRE, 0, workOrderMqMsg);
        log.info("线下处方删除、或设置医助不可见，作废工单：{}", workOrderMqMsg);
    }

    /**
     * 参加临观 返回 true
     * @param serialNumber
     * @return
     */
    private boolean checkActivityFlag(String serialNumber){
        if(StringUtils.isEmpty(serialNumber)){
            return false;
        }
        List<PresActivityRelationInfoBO> relations = activityPresRelationService.getActivityRelationBySerialNumbers(Lists.newArrayList(serialNumber));
        if(org.apache.commons.collections.CollectionUtils.isEmpty(relations)){
            return false;
        }
        for (PresActivityRelationInfoBO relation : relations) {
            if(Objects.equals(serialNumber, relation.getSerialNumber()) &&
                    Objects.equals(relation.getActivityFlag(), 1)){
                return true;
            }
        }
        return false;
    }

    private void sendConsultDoctorNotRecomExpireWorkOrder(UserInfoVO userInfo) {
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder()
                .eventId(EventIdConstant.CONSULT_DOCTOR_NOT_RECOM).build();
        workOrderMqMsg.setDoctorId(userInfo.getDoctorId());
        workOrderMqMsg.setPatientId(userInfo.getPatientId());
        mqMessageHandler.sendDelyMsg(TOPID_DOCTOR_ASSISTANT_WORK_ORDER, TAGID_WORK_ORDER_EXPIRE, 0, workOrderMqMsg);
        log.info("医生接诊开始后，1h内未开处方,线下处方已上传，作废工单：{}", workOrderMqMsg);
    }

    private DrMedicationRecomOffline buildAndSavePrescriptionOffline(PresOfflineSubmitDTO dto, UserInfoVO userInfo, List<DrStandardDiagnosis> diagnoses) {
        // 保存线下处方主表
        Date now = new Date();
        DrMedicationRecomOffline offline = new DrMedicationRecomOffline();
        String serialNumber = SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_RECOM_SERIAL_OFFLINE, userInfo.getDepartmentId());
        offline.setSerialNumber(serialNumber).setUcDoctorId(userInfo.getUcDoctorId()).setDoctorId(userInfo.getDoctorId())
                .setPatientId(userInfo.getPatientId()).setUcPatientId(userInfo.getUcPatientId())
                .setPurchaseTime(dto.getPurchaseTime()).setMedicineCycle(dto.getMedicineCycle())
                .setCreatedBy(userInfo.getUcDoctorId());
        this.save(offline);

        // 保存图片信息到处方文件表
        List<PrescriptionFile> files = new ArrayList<>();
        dto.getPrescriptionPicUrls().forEach(i -> {
            PrescriptionFile file = new PrescriptionFile();
            file.setBusinessId(offline.getId());
            file.setBusinessType(PrescriptionConstant.PRES_OFFLINE);
            file.setFileUrl(i);
            file.setCreatedBy(userInfo.getUcDoctorId());
            files.add(file);
        });
        prescriptionFileService.saveBatch(files);

        // 保存药品详情表
        batchSaveMedicationRecomDetails(dto, offline, now);

        // 保存处方诊断详情表
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            batchSaveDiagnosis(userInfo, diagnoses, offline, now,dto.getDiagnosisInfoList());
        }

        // 保存活动记录表
        ActivityRecord activityRecord = buildAndSaveActivityInfo(offline, dto, userInfo);

        // 保存处方活动关联表信息
        ActivityPresRelation relation = new ActivityPresRelation();
        relation.setActivityFlag(1).setDaModifyFlag(0).setPrescriptionType(PrescriptionConstant.PRES_OFFLINE)
                .setPrescriptionId(offline.getId()).setSerialNumber(serialNumber)
                .setActivityTemplateId(dto.getActivityTemplateId()).setCreatedBy(userInfo.getUcDoctorId());
        activityPresRelationService.save(relation);

        // rpc调用emr保存检查单信息到
        rpcSaveChecklistInfo(userInfo, offline, now, activityRecord, dto);

        return offline;
    }

    /**
     * 线下病历关联生成线下处方
     * @param dto
     * @param userInfo
     * @return
     */
    private DrMedicationRecomOffline buildAndSavePrescriptionOfflineRelationCase(PresOfflineSubmitDTO dto, UserInfoVO userInfo) {
        // 保存线下处方主表
        Date now = new Date();
        DrMedicationRecomOffline offline = new DrMedicationRecomOffline();
        String serialNumber = SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_RECOM_SERIAL_OFFLINE, userInfo.getDepartmentId());
        offline.setSerialNumber(serialNumber).setUcDoctorId(userInfo.getUcDoctorId()).setDoctorId(userInfo.getDoctorId())
                .setPatientId(userInfo.getPatientId()).setUcPatientId(userInfo.getUcPatientId())
                .setPatientProfileId(dto.getPatientProfileId())
                .setPurchaseTime(dto.getPurchaseTime()).setMedicineCycle(dto.getMedicineCycle())
                .setBusinessId(dto.getUploaderId()).setUploadType(dto.getUserRole()).setOfflineCaseId(dto.getOfflineCaseId())
                .setPatientPermission(dto.getPatientPermission()).setDoctorPermission(dto.getDoctorPermission())
                .setDoctorAssistantPermission(dto.getDoctorAssistantPermission()).setAssistPermission(dto.getAssistPermission())
                .setCreatedBy(dto.getUploaderId());
        this.save(offline);
        dto.setId(offline.getId());
        dto.setSerialNumber(offline.getSerialNumber());
//        try {
//            addDaPoints(offline,dto);
//        }catch (Exception e){
//            log.error("调用医生助手服务，新增医生助手积分失败 e:{}",e.toString());
//        }

        //保存线下处方图片
        this.batchSaveRecomFile(offline, dto);

        // 保存药品详情表
        // 新增自定义药品信息
        batchSaveMedicationRecomDetails(dto, offline, now);

        // 处理用药周期相关  @Since 2025-3-17 心身临观
        recomUtil.handleOfflineMedicationCyclePlan(offline, dto);

        // 保存处方诊断详情表
        batchSaveDiagnosisRelationCase(dto, offline.getId(), now);
        log.info("保存线下处方诊断信息，id:{}", offline.getId());

        // 保存活动记录表
        ActivityRecord activityRecord = buildAndSaveActivityInfo(offline, dto, userInfo);
        /**
         *不参加活动 可以不存处方活动关联表，检查单表中活动信息置空即可
         */
        if (dto.getIsFollowup() == 1){
            log.info("线下处方参加活动，处方id：{}，活动id={}， 活动名称：{}", offline.getId(), dto.getActivityTemplateId(), dto.getActivityTemplateName());

            // 保存处方活动关联表信息
            ActivityPresRelation relation = new ActivityPresRelation();
            relation.setActivityFlag(1).setDaModifyFlag(0).setPrescriptionType(PrescriptionConstant.PRES_OFFLINE)
                    .setPrescriptionId(offline.getId()).setSerialNumber(serialNumber)
                    .setActivityTemplateId(dto.getActivityTemplateId()).setCreatedBy(userInfo.getUcDoctorId());
            activityPresRelationService.save(relation);
            rpcSaveChecklistInfo(userInfo, offline, now, activityRecord, dto);

            //保存图片量表
            saveOrUpdatePictureSurvey(dto, offline);
            return offline;
        }

        // rpc调用emr保存检查单信息到
        rpcSaveChecklistInfo(userInfo, offline, now, new ActivityRecord(), dto);

        //保存图片量表
        saveOrUpdatePictureSurvey(dto, offline);

        return offline;
    }

    /**
     * 图片量表新增或更新
     */
    private void saveOrUpdatePictureSurvey(PresOfflineSubmitDTO dto, DrMedicationRecomOffline offline) {
        List<FileDTO> surveySendAnswerList = Optional.ofNullable(dto.getSurveySendAnswerList()).orElse(new ArrayList<>());
        dto.setSurveySendAnswerList(surveySendAnswerList);
        log.info("图片量表url:{}", surveySendAnswerList);

        if (CollUtil.isEmpty(surveySendAnswerList)) {
            log.info("未上传图片量表，跳过");
            return;
        }

        PictureSurveySendDTO pictureSurveySendDTO = new PictureSurveySendDTO();
        pictureSurveySendDTO.setId(dto.getSurveySendId())
                .setPictureFileList(dto.getSurveySendAnswerList())
                .setSubmitPersonId(dto.getUploaderId())
                .setSubmitPersonType(dto.getUserRole())
                .setWritingAt(new Date())
                .setDoctorId(dto.getDoctorId())
                .setUcDoctorId(dto.getUcDoctorId())
                .setPatientId(dto.getPatientId())
                .setUcPatientId(dto.getUcPatientId())
                .setRecomId(offline.getId())
                .setActivityFlag(dto.getIsFollowup())
                .setOnLine(YesNoEnum.YES.getValue());
        if (Objects.isNull(dto.getSurveySendId())) {
            pictureSurveySendDTO.setSendPersonId(dto.getUploaderId())
                    .setSendPersonType(dto.getUserRole());
        }
        log.info("线下处方图片量表参数：{}", pictureSurveySendDTO);
        pictureSurveySendDTO = doctorFeignClient.saveOrUpdatePictureSurvey(pictureSurveySendDTO);
        log.info("线下处方图片量表结果：{}", pictureSurveySendDTO);

        //回传量表信息
        List<FileDTO> pictureFileList = pictureSurveySendDTO.getPictureFileList();
        dto.setSurveySendId(pictureSurveySendDTO.getId())
                .setSurveySendAnswerList(pictureFileList);
        log.info("回传量表图片信息：{}", dto);
    }

    /**
     * 保存线下处方图片
     */
    private void batchSaveRecomFile(DrMedicationRecomOffline offline, PresOfflineSubmitDTO dto) {
        // 处理入参url
        List<String> prescriptionPicUrls = Optional.ofNullable(dto.getPrescriptionPicUrls()).orElse(new ArrayList<>());
        List<FileDTO> prescriptionPicUrlList = Optional.ofNullable(dto.getPrescriptionPicUrlList()).orElse(new ArrayList<>());
        dto.setPrescriptionPicUrlList(this.replaceUrlCutPrefix(prescriptionPicUrls, prescriptionPicUrlList));
        prescriptionPicUrlList = dto.getPrescriptionPicUrlList();
        log.info("处方图片url：{}", prescriptionPicUrlList);

        if (CollectionUtils.isNotEmpty(prescriptionPicUrlList)) {
            // 保存图片信息到处方文件表
            List<PrescriptionFile> files = new ArrayList<>();
            prescriptionPicUrlList.forEach(i -> {
                PrescriptionFile file = new PrescriptionFile();
                file.setBusinessId(offline.getId());
                file.setBusinessType(PrescriptionConstant.PRES_OFFLINE);
                file.setFileUrl(i.getFilePath());
                file.setRemark(i.getFileName());
                file.setCreatedBy(offline.getUcDoctorId());
                files.add(file);
            });
            prescriptionFileService.saveBatch(files);

            Map<String, PrescriptionFile> prescriptionFileMap = files.stream().collect(Collectors.toMap(PrescriptionFile::getFileUrl, x -> x));
            for (FileDTO fileDTO : prescriptionPicUrlList) {
                Long prescriptionFileId = Optional.ofNullable(prescriptionFileMap.get(fileDTO.getFilePath()))
                        .map(PrescriptionFile::getId).orElse(null);
                fileDTO.setBusinessId(prescriptionFileId);
            }

            log.info("保存线下处方图片信息，id:{},dto:{}", offline.getId(), dto);
        }
    }


    private void addDaPoints(DrMedicationRecomOffline offline ,PresOfflineSubmitDTO dto){
        if (offline.getUploadType() == 4){
            log.info("保存线下处方主表成功，id：{}", offline.getId());
            Integer count = this.count(new LambdaQueryWrapper<DrMedicationRecomOffline>()
                    .eq(DrMedicationRecomOffline::getDeleteFlag,DelFlagEnum.NO)
                    .eq(DrMedicationRecomOffline::getUcPatientId,offline.getUcPatientId())
                    .ne(DrMedicationRecomOffline::getId,offline.getId())
            );
            Integer followUpCount = followupServiceApi.getNoCancelFollowUpPlanCountByUcPatientId(offline.getUcPatientId()).getData();
            log.info("存在随访计划个数followUpCount:{} 线下处方个数:{} ",followUpCount,count);
            if (count == 0 && followUpCount == 0){
                log.info("此次添加为首次线下处方 ，id：{}", offline.getId());
                AddPointsByRecommendRequest request = new  AddPointsByRecommendRequest();
                request.setAddDate(LocalDateTime.now());
                request.setUcPatientId(offline.getUcPatientId());
                request.setUcDoctorAssistantId(dto.getUploaderId());
                CommonResponse<Void> commonResponse = workPointsRemoteApi.addPointsByOfflineRecommend(request);
                log.info("调用医生助手积分新增接口 ，commonResponse：{}", commonResponse);
            }
        }
    }

    private void removePrescriptionOfflineRelationCase(Long presOfflineId, PresOfflineSubmitDTO presOfflineSubmitDTO) {
        //删除主表
        this.removeById(presOfflineId);
        //批量删除处方图片信息
        log.info("批量删除处方图片信息，线下处方id={},", presOfflineId);
        prescriptionFileService.remove(Wrappers.<PrescriptionFile>lambdaQuery()
                .eq(PrescriptionFile::getBusinessId, presOfflineId)
                .eq(PrescriptionFile::getBusinessType, PrescriptionConstant.PRES_OFFLINE));

        //批量删除药品详情表
        log.info("批量删除药品详情表，线下处方id={}", presOfflineId);
        medicationRecomDetailService.remove(Wrappers.<MedicationRecomDetail>lambdaQuery()
                .eq(MedicationRecomDetail::getRecommendId, presOfflineId)
                .eq(MedicationRecomDetail::getPrescriptionType, PrescriptionConstant.PRES_OFFLINE));

        //批量更新处方诊断详情表
        log.info("更新诊断信息表，线下处方id={} ", presOfflineId);
        medicationRecomDiagnosisService.remove(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery()
                .eq(DrMedicationRecomDiagnosis::getRecommendId, presOfflineId)
                .eq(DrMedicationRecomDiagnosis::getPrescriptionType, PrescriptionConstant.PRES_OFFLINE));

        //rpc调用emr 删除检查单信息
        emrFeignClient.removeChecklistInfo(presOfflineId);

        //删除图片量表
        if (Objects.nonNull(presOfflineSubmitDTO.getSurveySendId())) {
            log.info("删除图片量表:{}", presOfflineSubmitDTO.getSurveySendId());
            doctorFeignClient.deletePictureSurvey(presOfflineSubmitDTO.getSurveySendId());
        }
    }


    private DrMedicationRecomOffline updatePrescriptionOfflineRelationCase(PresOfflineSubmitDTO dto, UserInfoVO userInfo) {
        Long presOfflineId = dto.getId();
        String serialNumber = dto.getSerialNumber();

        Date now = new Date();
        DrMedicationRecomOffline offline = new DrMedicationRecomOffline();
        offline.setSerialNumber(serialNumber);
        offline.setId(presOfflineId);
        offline.setPurchaseTime(dto.getPurchaseTime());
        offline.setMedicineCycle(dto.getMedicineCycle());
        offline.setPatientPermission(dto.getPatientPermission());
        offline.setDoctorAssistantPermission(dto.getDoctorAssistantPermission());
        offline.setAssistPermission(dto.getAssistPermission());
        if (YesNoEnum.isYes(dto.getPrescriptionFlag()) || YesNoEnum.isYes(dto.getPermissionFlag())) {
            // 处方信息或权限信息更新
            offline.setChangedAt(now);
            this.updateById(offline);
        }
        offline = this.getById(presOfflineId);
        dto.setSerialNumber(offline.getSerialNumber());

        //批量更新处方图片信息
        if (YesNoEnum.isYes(dto.getPrescriptionPicUrlsFlag())) {
            log.info("线下处方id={}, MedicationFlag={}, 更新处方图片:{}", presOfflineId, dto.getMedicationFlag(), dto.getPrescriptionPicUrls());
            prescriptionFileService.remove(Wrappers.<PrescriptionFile>lambdaQuery()
                    .eq(PrescriptionFile::getBusinessId, presOfflineId)
                    .eq(PrescriptionFile::getBusinessType, PrescriptionConstant.PRES_OFFLINE));
            // 保存线下处方图片
            this.batchSaveRecomFile(offline, dto);
        }


        //批量更新药品详情表
        if (YesNoEnum.isYes(dto.getMedicationFlag())) {
            log.info("线下处方id={}, MedicationFlag={}, 更新药品详情表 spuId:{}, medicationName:{}", presOfflineId, dto.getMedicationFlag(), dto.getSpuIds(), dto.getMedicationNames());
            medicationRecomDetailService.remove(Wrappers.<MedicationRecomDetail>lambdaQuery()
                    .eq(MedicationRecomDetail::getRecommendId, presOfflineId)
                    .eq(MedicationRecomDetail::getPrescriptionType, PrescriptionConstant.PRES_OFFLINE));
            batchSaveMedicationRecomDetails(dto, offline, now);
        }

        //批量更新处方诊断详情表
        if (YesNoEnum.isYes(dto.getCaseDiagnosisFlag())) {
            log.info("线下处方id={}, CaseDiagnosisFlag={}, 更新诊断信息表:{}", presOfflineId, dto.getCaseDiagnosisFlag(), dto.getCaseDiagnosisList());
            medicationRecomDiagnosisService.remove(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery()
                    .eq(DrMedicationRecomDiagnosis::getRecommendId, presOfflineId)
                    .eq(DrMedicationRecomDiagnosis::getPrescriptionType, PrescriptionConstant.PRES_OFFLINE));
            batchSaveDiagnosisRelationCase(dto, offline.getId(),now);
        }

        if (YesNoEnum.isYes((dto.getActivityFlag()))) {
            log.info("线下处方id={}, ActivityFlag={}, 更新线下处方参加活动，新增活动id={}, 活动名称={}", presOfflineId, dto.getActivityFlag(),
                    dto.getActivityTemplateId(), dto.getActivityTemplateName());
            // 保存活动记录表
            ActivityRecord activityRecord = buildAndSaveActivityInfo(offline, dto, userInfo);
            // 保存处方活动关联表信息
            ActivityPresRelation relation = new ActivityPresRelation();
            relation.setActivityFlag(1).setDaModifyFlag(0).setPrescriptionType(PrescriptionConstant.PRES_OFFLINE)
                    .setPrescriptionId(offline.getId()).setSerialNumber(serialNumber)
                    .setActivityTemplateId(dto.getActivityTemplateId()).setCreatedBy(userInfo.getUcDoctorId());
            activityPresRelationService.save(relation);

            log.info("线下处方id={}, ActivityFlag={}, 更新线下处方参加活动，清除检查单信息", presOfflineId, dto.getChecklistUrls());
            emrFeignClient.removeChecklistInfo(presOfflineId);
            log.info("线下处方id={}, ActivityFlag={}, 更新线下处方参加活动，新增检查单信息", presOfflineId, dto.getChecklistUrls());
            rpcSaveChecklistInfo(userInfo, offline, now, activityRecord, dto);

        }
        //rpc调用emr 批量更新检查单信息
        if (YesNoEnum.isYes(dto.getChecklistUrlsFlag())) {
            emrFeignClient.removeChecklistInfo(presOfflineId);
            rpcSaveChecklistInfo(userInfo, offline, now, new ActivityRecord(), dto);
        }

        //保存图片量表
        saveOrUpdatePictureSurvey(dto, offline);

        return offline;
    }

    private void batchSaveMedicationRecomDetails(PresOfflineSubmitDTO dto, DrMedicationRecomOffline offline, Date now) {
        List<MedicationRecomDetail> details = new ArrayList<>();
        //自定义药品信息处理
        if (CollectionUtils.isEmpty(dto.getSpuIds())){
            List<String> medicationNames = dto.getMedicationNames();
            if (CollectionUtils.isNotEmpty(medicationNames)){
                List<Long> skuIdList = dto.getSkuIdList();
                for (int i = 0; i < medicationNames.size(); i++) {
                    String medicationName = medicationNames.get(i);
                    MedicationRecomDetail detail = new MedicationRecomDetail();
                    detail.setRecommendId(offline.getId());
                    detail.setPid(0L);
                    detail.setSkuId(0L);
                    detail.setName(medicationName);
                    detail.setCommonName(medicationName);
                    detail.setQuantity(0);
                    detail.setCreatedAt(now);
                    detail.setChangedAt(now);
                    detail.setUsages("");
                    detail.setBakup("");
                    detail.setDosageCycle((double) 0);
                    detail.setDosageCycleUnit("");
                    detail.setDosageCount("");
                    detail.setEachDosageCount("");
                    detail.setEachDoseUnit("");
                    detail.setUsageMethod("");
                    detail.setUsageTime("");
                    detail.setDrugCycle((double) 0);
                    detail.setDrugCycleUnit("");
                    detail.setQuantityUnit("");
                    detail.setSalePrice(0);
                    detail.setRecomName("");
                    detail.setPrescriptionType(PrescriptionConstant.PRES_OFFLINE);

                    if (CollectionUtil.isNotEmpty(skuIdList) && skuIdList.size() > i) {
                        detail.setSkuId(skuIdList.get(i));
                    }
                    details.add(detail);
                }
            }
            medicationRecomDetailService.saveBatch(details);
            log.info("保存线下处方详情，id:{}, 药品列表:{}", offline.getId(), medicationNames);
            return;
        }

        ResultVO<List<ProductBO>> resultVO = productRemoteFacade.getProductListByIds(new HashSet<>(dto.getSpuIds()));
        if (resultVO.isSuccess()) {
            List<ProductBO> productBOS = resultVO.getData();
            Map<Long, String> map = null;
            if (CollectionUtils.isNotEmpty(productBOS)) {
                map = productBOS.stream().collect(Collectors.toMap(ProductBO::getId, ProductBO::getName));
            }

            for (Long spuId : dto.getSpuIds()) {
                MedicationRecomDetail detail = new MedicationRecomDetail();
                detail.setRecommendId(offline.getId());
                detail.setPid(spuId);
                detail.setSkuId(0L);
                if (CollectionUtils.isNotEmpty(map)) {
                    detail.setName(map.get(spuId));
                }
                detail.setCommonName("");
                detail.setQuantity(0);
                detail.setCreatedAt(now);
                detail.setChangedAt(now);
                detail.setUsages("");
                detail.setBakup("");
                detail.setDosageCycle((double) 0);
                detail.setDosageCycleUnit("");
                detail.setDosageCount("");
                detail.setEachDosageCount("");
                detail.setEachDoseUnit("");
                detail.setUsageMethod("");
                detail.setUsageTime("");
                detail.setDrugCycle((double) 0);
                detail.setDrugCycleUnit("");
                detail.setQuantityUnit("");
                detail.setSalePrice(0);
                detail.setRecomName("");
                detail.setPrescriptionType(PrescriptionConstant.PRES_OFFLINE);

                details.add(detail);
            }
            medicationRecomDetailService.saveBatch(details);
        }
    }

    private void batchSaveDiagnosis(UserInfoVO userInfo, List<DrStandardDiagnosis> diagnoses, DrMedicationRecomOffline offline, Date now, List<DiagnosisRecomVO> diagnosisInfoList) {
        List<DrMedicationRecomDiagnosis> diagnosisList = new ArrayList<>();
        for (int j = 0; j < diagnoses.size(); j++) {
            DrMedicationRecomDiagnosis diagnosis = new DrMedicationRecomDiagnosis();
            DrStandardDiagnosis i = diagnoses.get(j);
            DiagnosisRecomVO diagnosisRecomVO=new  DiagnosisRecomVO ();
            if(CollectionUtils.isNotEmpty(diagnosisInfoList)){
                diagnosisRecomVO = diagnosisInfoList.get(j);
            }
            diagnosis.setDiagnosisId(i.getId());
            diagnosis.setName(i.getName());
            diagnosis.setRecommendId(offline.getId());
            diagnosis.setType(0);
            diagnosis.setPrescriptionType(PrescriptionConstant.PRES_OFFLINE);
            diagnosis.setVersion(0);
            diagnosis.setChangedBy(userInfo.getUcDoctorId().toString());
            diagnosis.setCreatedBy(userInfo.getUcDoctorId().toString());
            diagnosis.setCreatedAt(now);
            diagnosis.setChangedAt(now);
            diagnosis.setRemark(diagnosisRecomVO.getRemark());
            diagnosisList.add(diagnosis);
        }
        medicationRecomDiagnosisService.saveBatch(diagnosisList);
    }


    /**
     * 保存线下处方诊断信息、自定义诊断
     * @param dto
     * @param id
     * @param now
     */
    private void batchSaveDiagnosisRelationCase(PresOfflineSubmitDTO dto, Long id, Date now) {
        List<DiagnosisDTO> caseDiagnosisList = dto.getCaseDiagnosisList();
        if (CollectionUtils.isNotEmpty(caseDiagnosisList)){
            List<DrMedicationRecomDiagnosis> diagnosisList = caseDiagnosisList.stream().map(diagnosisDTO -> {
                DrMedicationRecomDiagnosis diagnosis = new DrMedicationRecomDiagnosis();
                diagnosis.setDiagnosisId(Objects.nonNull(diagnosisDTO.getDiagnosisId())? diagnosisDTO.getDiagnosisId() : 0L);
                diagnosis.setName(diagnosisDTO.getDiagnosisName());
                diagnosis.setRecommendId(id);
                if (DiagnosisDTO.DIAGNOSIS_TYPE_CUSTOMIZE == diagnosisDTO.getDiagnosisType()) {
                    diagnosis.setType(1);
                } else {
                    diagnosis.setType(0);
                }
                diagnosis.setPrescriptionType(PrescriptionConstant.PRES_OFFLINE);
                diagnosis.setVersion(0);
                diagnosis.setChangedBy(dto.getUploaderId().toString());
                diagnosis.setCreatedBy(dto.getUploaderId().toString());
                diagnosis.setCreatedAt(now);
                diagnosis.setChangedAt(now);
                return diagnosis;
            }).collect(Collectors.toList());
            medicationRecomDiagnosisService.saveBatch(diagnosisList);
        }
    }



    private void rpcSaveChecklistInfo(UserInfoVO userInfo, DrMedicationRecomOffline offline, Date now, ActivityRecord activityRecord, PresOfflineSubmitDTO dto) {
        // 处理入参url
        List<String> checklistUrls = Optional.ofNullable(dto.getChecklistUrls()).orElse(new ArrayList<>());
        List<FileDTO> checklistUrlList = Optional.ofNullable(dto.getChecklistUrlList()).orElse(new ArrayList<>());
        dto.setChecklistUrlList(this.replaceUrlCutPrefix(checklistUrls, checklistUrlList));
        checklistUrlList = dto.getChecklistUrlList();
        log.info("检查单图片url：{}", checklistUrlList);

        if (CollectionUtils.isEmpty(checklistUrlList)) {
            log.info("未上传检查单, 直接跳过");
            return;
        }

        ChecklistClinicalDTO checklistDto = new ChecklistClinicalDTO();
        checklistDto.setActivityId(Optional.ofNullable(activityRecord.getId()).orElse(0L));
        checklistDto.setActivityName(Optional.ofNullable(activityRecord.getActivityTemplateName()).orElse(""));
        checklistDto.setActivityType(Optional.ofNullable(activityRecord.getActivityType()).orElse(1));
        // 此时没有随访计划  设置0
        checklistDto.setDaPlanId(0L);
        checklistDto.setPatientId(userInfo.getPatientId());
        checklistDto.setPatientName(userInfo.getPatientName());
        checklistDto.setUcPatientId(userInfo.getUcPatientId());
        checklistDto.setSerialNumber(offline.getSerialNumber());
        checklistDto.setRecommendId(offline.getId());
        checklistDto.setRecommendType(PrescriptionConstant.PRES_OFFLINE);
        // 上传人类型 1 患者  2医生
        checklistDto.setUploadType(offline.getUploadType());
        checklistDto.setUploadTime(now);
        checklistDto.setUpdateType(dto.getUserRole());
        checklistDto.setUpdateId(dto.getUploaderId());
        checklistDto.setDoctorId(offline.getDoctorId());
        checklistDto.setUcDoctorId(offline.getUcDoctorId());
        checklistDto.setSource(ChecklistSourceEnum.CASE_HISTORY_SOURCE.getCode());
        checklistDto.setCaseId(offline.getOfflineCaseId());
        checklistDto.setChecklistUrlList(dto.getChecklistUrlList());
        log.info("更新检查单参数: checklistDto{}", checklistDto);
        ChecklistClinicalDTO checklistClinicalDTO = emrFeignClient.offlineUploadChecklistFileWithGet(checklistDto);
        log.info("检查单结果：{}", checklistClinicalDTO);
        AssertUtils.notNull(checklistClinicalDTO, "保存检查单失败");

        checklistUrlList = checklistClinicalDTO.getChecklistUrlList();
        dto.setChecklistUrlList(checklistUrlList);
        log.info("回传检查单图片id：{}", JsonUtils.toJSONString(dto));
    }

    @Override
    @Transactional
    public CommonResponse<Void> prescriptionOfflineModify(Long presOfflineId, Long activityTemplateId) {
        // 校验医助身份
        Long ucUSerId = UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);

        // 校验是否被修改过 只能修改一次
        DrMedicationRecomOffline offline = this.getById(presOfflineId);
        AssertUtils.notNull(offline, "处方不存在");

        // 查询是否被医助修改
        ActivityPresRelation relation = activityPresRelationService
                .getRelationByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);
        AssertUtils.notTrue(relation == null, "数据异常，未查询到相关处方活动信息");
        AssertUtils.notTrue(relation.getActivityTemplateId().equals(activityTemplateId), "您并未修改活动类型");
        AssertUtils.notTrue(relation.getDaModifyFlag() == 1, "活动名称仅允许修改一次，您已修改一次不能重复修改");

        // 查询活动记录表  如果判定状态为已判定，则不能修改
        ActivityRecord activity = activityService.getActivityByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);
        AssertUtils.notNull(activity, "未查询到活动记录");
        AssertUtils.notTrue(PrescriptionConstant.CURE_STATUS_INIT != activity.getCureStatus()
                && PrescriptionConstant.CURE_STATUS_CURING != activity.getCureStatus(), "治疗状态为待判定或治疗中时 才能修改活动");

        // 修改活动记录表的值  并更新ActivityPresRelation的daModifyFlag字段
        LambdaUpdateWrapper<ActivityPresRelation> updateWrapper = Wrappers.<ActivityPresRelation>lambdaUpdate()
                .eq(ActivityPresRelation::getPrescriptionId, presOfflineId)
                .set(ActivityPresRelation::getDaModifyFlag, 1)
                .set(ActivityPresRelation::getChangedBy, ucUSerId);
        LambdaUpdateWrapper<ActivityRecord> updateActivityWrapper = Wrappers.<ActivityRecord>lambdaUpdate()
                .eq(ActivityRecord::getRecommendId, presOfflineId)
                .set(ActivityRecord::getChangedBy, ucUSerId);
        if (activityTemplateId != null && activityTemplateId != 0L) {
            ActivityTemplateBO templateInfo = activityTemplateService.getActivityTemplateInfoById(activityTemplateId);
            // 校验当前被修改的活动有效   ???? 是否需要校验
            AssertUtils.notTrue(!effectActivity(templateInfo), "当前活动未启用或不在有效期内");
            updateWrapper.set(ActivityPresRelation::getActivityTemplateId, activityTemplateId);
            updateActivityWrapper.set(ActivityRecord::getActivityTemplateId, activityTemplateId)
                    .set(ActivityRecord::getActivityTemplateName, templateInfo.getActivityTemplateName());
        } else {
            // 修改为无活动时修改为0，且非临观   修改未不参加活动时  活动模板id不修改  只修改为无效
            updateWrapper.set(ActivityPresRelation::getActivityTemplateId, 0).set(ActivityPresRelation::getActivityFlag, 0);
            updateActivityWrapper.set(ActivityRecord::getEffectiveStatus, 0);
        }

        // 更新状态
        activityPresRelationService.update(updateWrapper);
        activityService.update(updateActivityWrapper);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<PageResult<PresOfflineListDalVO>> prescriptionOfflineListDa(PresOfflineListDaDTO dto) {
        // 校验医助身份
        UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);

        // 以医生用户中心id为条件查询
        Integer pageSize = dto.getPageSize();
        Integer pageNo = dto.getPageNo();
        Page<DrMedicationRecomOffline> pageQuery = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<DrMedicationRecomOffline> query = Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .eq(DrMedicationRecomOffline::getUcDoctorId, dto.getUcDoctorId())
                .orderByDesc(DrMedicationRecomOffline::getCreatedAt);
        IPage<DrMedicationRecomOffline> offlineIPage = this.page(pageQuery, query);

        // 为空时返回
        if (CollectionUtils.isEmpty(offlineIPage.getRecords())) {
            return CommonResponse.success(new PageResult<>(new ArrayList<>(), (int) offlineIPage.getTotal(), pageSize, pageNo));
        }

        // 不为空时 查询活动记录里面的临观活动信息和随访计划id
        List<DrMedicationRecomOffline> records = offlineIPage.getRecords();
        List<Long> presIds = records.stream().map(DrMedicationRecomOffline::getId).collect(Collectors.toList());
        List<ActivityRecord> activityRecordList = activityService.listByPresIdsAndType(presIds, PrescriptionConstant.PRES_OFFLINE);

        // 获取诊断列表 转为map  key: 处方id, value 诊断
        List<DrMedicationRecomDiagnosis> diagnosisList = medicationRecomDiagnosisService
                .listByPresIdsAndType(presIds, PrescriptionConstant.PRES_OFFLINE);
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap = diagnosisList.stream()
                .collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId, Collectors.toList()));

        Map<Long, ActivityRecord> activityMap = activityRecordList.stream().collect(Collectors.toMap(ActivityRecord::getRecommendId, i -> i));
        List<PresOfflineListDalVO> resultList = offlineIPage.getRecords().stream().map(offline -> {
            PresOfflineListDalVO presOffline = new PresOfflineListDalVO();
            presOffline.setPrescriptionId(offline.getId());
            presOffline.setCreatedAt(offline.getCreatedAt());
            presOffline.setSerialNumber(offline.getSerialNumber());
            presOffline.setMedicineCycle(offline.getMedicineCycle());

            // 设置活动相关信息
            ActivityRecord activityRecord = activityMap.get(offline.getId());
            if (activityRecord != null) {
                presOffline.setFollowUpPlanId(activityRecord.getDaPlanId());
                presOffline.setActivityTemplateName(activityRecord.getActivityTemplateName());
            }

            // 设置诊断list
            List<DrMedicationRecomDiagnosis> collect = diagnosisMap.get(offline.getId());
            if (CollectionUtils.isNotEmpty(collect)) {
                presOffline.setDiagnosisNames(collect.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList()));
            }
            //设置诊断信息
            List<Long> longs = Arrays.asList(offline.getId());
            List<DiagnosisRecomVO> vos= this.medicationRecomMapper.getDiagnosisInfoOffline(longs);
            presOffline.setDiagnosisInfoList(vos);
            return presOffline;
        }).collect(Collectors.toList());

        return CommonResponse.success(new PageResult<>(resultList, (int) offlineIPage.getTotal(), pageSize, pageNo));
    }

    @Override
    public CommonResponse<PresOfflineDetailDalVO> prescriptionOfflineDetailDa(Long presOfflineId) {
        // 校验医助身份
        UserUtils.checkRole(AccountTypeEnum.DOCTOR_ASSISTANT);
        PresOfflineDetailDalVO vo = getAllPresOfflineDetail(presOfflineId);
        return CommonResponse.success(vo);
    }

    /**
     * 查询线下处方详情
     * */
    public PresOfflineDetailDalVO getAllPresOfflineDetail(Long presOfflineId){
        // 查询线下处方基本信息  查询处方记录相关信息
        DrMedicationRecomOffline offline = this.getById(presOfflineId);
        AssertUtils.notNull(offline, "处方不存在");
        ActivityRecord activityRecord = activityService.getActivityByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询图片信息
        List<String> prescriptionPicUrls = prescriptionFileService
                .getPrescriptionPicUrlsByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询详情表得到药品名
        List<String> spuNames = medicationRecomDetailService
                .getSpuNamesByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询患者信息 医生信息 和医助信息
        Set<Long> set = new HashSet<>();
        if (activityRecord != null) {
            set.add(activityRecord.getAssertAccountBy());
            set.add(activityRecord.getAssertCureBy());
        }
        Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(offline.getPatientId()
                , null, null, set));
        UserInfoVO usersInfo = result.getData();

        // 查询是否被医助修改
        ActivityPresRelation relation = activityPresRelationService
                .getRelationByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);


        // 查询当前有效的活动模板
        List<ActivityTemplateBO> templateList = activityTemplateService.getValidActivityList(PrescriptionConstant.PRES_OFFLINE);

        // 查询诊断信息
        List<DrMedicationRecomDiagnosis> diagnoses = medicationRecomDiagnosisService
                .listByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 处理结果
        PresOfflineDetailDalVO vo = buildDetailVO(offline, activityRecord, prescriptionPicUrls
                , spuNames, usersInfo, templateList, relation, diagnoses);
        //设置诊断信息
        List<Long> longs = Arrays.asList(offline.getId());
        List<DiagnosisRecomVO> vos= this.medicationRecomMapper.getDiagnosisInfoOffline(longs);
        vo.setDiagnosisInfoList(vos);
        return vo;
    }

    @Override
    public CommonResponse<PresOfflineDetailImlVO> prescriptionOfflineDetailIm(Long presOfflineId) {
        // 查询线下处方基本信息  查询处方记录相关信息
        DrMedicationRecomOffline offline = this.getById(presOfflineId);
        AssertUtils.notNull(offline, "处方不存在");
        ActivityRecord activityRecord = activityService.getActivityByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询图片信息
        List<String> prescriptionPicUrls = prescriptionFileService
                .getPrescriptionPicUrlsByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询诊断信息
        List<DrMedicationRecomDiagnosis> diagnoses = medicationRecomDiagnosisService
                .listByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询详情表得到药品名
        List<String> spuNames = medicationRecomDetailService
                .getSpuNamesByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询检查单信息
        List<ChecklistSimpleVO> checklistVOList = emrFeignClient.getCheckListInfoByPresSerialNumber(offline.getSerialNumber());
        List<String> checklistUrls = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(checklistVOList)) {
            checklistUrls = checklistVOList.get(0).getChecklistUrls();
        }
        log.info("查询信息：activity：{}, fileList:{}, checklistUrl:{}", activityRecord, prescriptionPicUrls, checklistUrls);

        // 查询是否被医助修改
        ActivityPresRelation relation = activityPresRelationService
                .getRelationByPresIdAndType(presOfflineId, PrescriptionConstant.PRES_OFFLINE);

        // 查询患者信息
        Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(offline.getPatientId()
                , null, null, null));

        PresOfflineDetailImlVO vo = new PresOfflineDetailImlVO();
        vo.setPrescriptionId(presOfflineId);
        vo.setMedicineCycle(offline.getMedicineCycle());
        vo.setPurchaseTime(offline.getPurchaseTime());
        vo.setPrescriptionPicUrls(prescriptionPicUrls);
        vo.setChecklistUrls(checklistUrls);
        vo.setSpuNames(spuNames);
        vo.setPatientId(offline.getPatientId());
        if (result.getData() != null) {
            vo.setPatientName(result.getData().getPatientName());
            vo.setPatientPhone(result.getData().getPatientPhone());
        }
        if (activityRecord != null) {
            vo.setActivityTemplateId(activityRecord.getActivityTemplateId());
            vo.setActivityTemplateName(activityRecord.getActivityTemplateName());
        }
        if (relation != null) {
            vo.setModifiedFlag(relation.getDaModifyFlag() == 1);
        }
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            List<String> names = Lists.newArrayListWithCapacity(diagnoses.size());
            List<DiagnosisRecomVO> recomVOList = Lists.newArrayListWithCapacity(diagnoses.size());
            diagnoses.forEach(info ->{
                names.add(info.getName());
                DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
                recomVO.setDiagnosisId(info.getDiagnosisId());
                recomVO.setRecommendId(info.getRecommendId());
                recomVO.setDiagnosisName(info.getName());
                recomVO.setRemark(info.getRemark());
                recomVOList.add(recomVO);
            });
            vo.setDiagnosisNames(names);
            vo.setDiagnosisInfoList(recomVOList);
        }
        return CommonResponse.success(vo);
    }

    private PresOfflineDetailDalVO buildDetailVO(DrMedicationRecomOffline offline, ActivityRecord activity
            , List<String> prescriptionPicUrls, List<String> spuNames, UserInfoVO usersInfo
            , List<ActivityTemplateBO> templateList, ActivityPresRelation relation, List<DrMedicationRecomDiagnosis> diagnoses) {
        PresOfflineDetailDalVO vo = BeanMapper.map(offline, PresOfflineDetailDalVO.class);
        vo.setPrescriptionId(offline.getId());
        vo.setPrescriptionPicUrls(prescriptionPicUrls);
        vo.setSpuNames(spuNames);
        if (activity != null) {
            vo.setActivityTemplateId(activity.getActivityTemplateId());
            vo.setActivityTemplateName(activity.getActivityTemplateName());
            vo.setFollowUpPlanId(activity.getDaPlanId());
            ActivityInfoVO activityInfoVO = BeanMapper.map(activity, ActivityInfoVO.class);

            // 当为默认值时 设置为null， 即不设置值
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date defaultDate = null;
            try {
                defaultDate = sdf.parse("2000-01-01 00:00:00");
            } catch (ParseException ignored) {
            }
            if (activityInfoVO.getAssertCureTime().before(defaultDate)) {
                activityInfoVO.setAssertCureTime(null);
            }
            if (activityInfoVO.getAssertAccountTime().before(defaultDate)) {
                activityInfoVO.setAssertAccountTime(null);
            }

            if (usersInfo != null) {
                Map<Long, String> map = usersInfo.getDoctorAssistantMap();
                if (CollectionUtils.isNotEmpty(map)) {
                    activityInfoVO.setAssertAccountName(map.get(activity.getAssertAccountBy()));
                    activityInfoVO.setAssertCureName(map.get(activity.getAssertCureBy()));
                }
            }
            vo.setActivityInfoVO(activityInfoVO);
        }
        if (usersInfo != null) {
            vo.setPatientName(usersInfo.getPatientName());
            vo.setPatientPhone(usersInfo.getPatientPhone());
        }
        if (CollectionUtils.isNotEmpty(templateList)) {
            vo.setActivityTemplateInfos(templateList);
        }
        if (relation != null) {
            vo.setDaModifyFlag(relation.getDaModifyFlag());
        }
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            List<String> names = diagnoses.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
            vo.setDiagnosisNames(names);
        }
        vo.setMedicineCycle(offline.getMedicineCycle());
        vo.setSerialNumber(offline.getSerialNumber());
        vo.setCreatedAt(offline.getCreatedAt());
        vo.setPurchaseTime(offline.getPurchaseTime());
        vo.setPatientId(offline.getPatientId());
        return vo;
    }

    private List<DrStandardDiagnosis> checkSubmitPresOfflineParam(PresOfflineSubmitDTO presOfflineSubmitDTO) {
        // 校验活动模板有效性 药品在模板内
        ActivityTemplateBO info = activityTemplateService.getActivityTemplateInfoById(presOfflineSubmitDTO.getActivityTemplateId());
        AssertUtils.notNull(info, "当前活动不存在");
        AssertUtils.notTrue(!effectActivity(info), "当前活动未启用或不在有效期内");
        presOfflineSubmitDTO.setActivityTemplateName(info.getActivityTemplateName());

        // 校验诊断存在，查询诊断名并赋值
        Set<Long> diagnosesSet = new HashSet<>(presOfflineSubmitDTO.getDiagnosisIds());
        List<DrStandardDiagnosis> diagnoses = standardDiagnosisDao.findByIds(diagnosesSet);
        if (diagnoses.size() != diagnosesSet.size()) {
            Set<Long> collect = diagnoses.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toSet());
            diagnosesSet.removeAll(collect);
            AssertUtils.notTrue(CollectionUtils.isNotEmpty(diagnosesSet), "诊断不存在, diagnosisIds=" + diagnosesSet);
        }

        // 处理入参url
        presOfflineSubmitDTO.setPrescriptionPicUrls(replaceUrlCutPrefix(presOfflineSubmitDTO.getPrescriptionPicUrls()));
        if (CollectionUtils.isNotEmpty(presOfflineSubmitDTO.getChecklistUrls())) {
            presOfflineSubmitDTO.setChecklistUrls(replaceUrlCutPrefix(presOfflineSubmitDTO.getChecklistUrls()));
        }
        return diagnoses;
    }


    private void checkSubmitPresOfflineRelationCase(PresOfflineSubmitDTO presOfflineSubmitDTO) {
        // 校验活动模板有效性 药品在模板内
        ActivityTemplateBO info = activityTemplateService.getActivityTemplateInfoById(presOfflineSubmitDTO.getActivityTemplateId());
        AssertUtils.notNull(info, "当前活动不存在");
        AssertUtils.notTrue(!effectActivity(info), "当前活动未启用或不在有效期内");
        presOfflineSubmitDTO.setActivityTemplateName(info.getActivityTemplateName());
    }

    private List<FileDTO> replaceUrlCutPrefix(List<String> picUrls, List<FileDTO> picUrlList){
        List<FileDTO> list = Optional.ofNullable(picUrlList).orElse(new ArrayList<>());
        picUrls = Optional.ofNullable(picUrls).orElse(new ArrayList<>());
        for(String url: picUrls){
            String defaultName = FileUtil.getDefaultName(url);
            FileDTO fileDTO = FileDTO.builder()
                    .filePath(url)
                    .fileName(defaultName).build();
            list.add(fileDTO);
        }
        this.replaceUrlCutPrefixWithFileVO(list);
        return list;
    }



    private List<String> replaceUrlCutPrefix(List<String> picUrls) {
        List<String> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(picUrls)) {
            return list;
        }
        for (String url : picUrls) {
            list.add(StringUtils.replace(url, filePrefix, ""));
        }
        return list;
    }

    private void replaceUrlCutPrefixWithFileVO(List<FileDTO> picUrls) {
        if (CollUtil.isEmpty(picUrls)) {
            return;
        }
        for (FileDTO urlFile : picUrls) {
            String url = Optional.ofNullable(urlFile.getFilePath()).orElse("");
            // 包含前缀  去除
            urlFile.setFilePath(url.replace(filePrefix, ""));
        }
    }

    private ActivityRecord buildAndSaveActivityInfo(DrMedicationRecomOffline offline, PresOfflineSubmitDTO dto, UserInfoVO userInfo) {

        ActivityRecord activityRecord = new ActivityRecord();
        // 线下没有互联网医院 设置默认0   其他字段用默认值就好
        activityRecord.setSerialNumber(offline.getSerialNumber());
        activityRecord.setActivityTemplateId(dto.getActivityTemplateId());
        activityRecord.setActivityTemplateName(dto.getActivityTemplateName());
        activityRecord.setActivityType(PrescriptionConstant.PRES_OFFLINE);
        activityRecord.setRecommendId(offline.getId());
        activityRecord.setPurchaseTime(dto.getPurchaseTime());
        activityRecord.setDoctorName(userInfo.getDoctorName());
        activityRecord.setDoctorId(userInfo.getDoctorId());
        activityRecord.setUcDoctorId(userInfo.getUcDoctorId());
        activityRecord.setPatientId(userInfo.getPatientId());
        activityRecord.setPatientName(userInfo.getPatientName());
        activityRecord.setUcPatientId(userInfo.getUcPatientId());
        activityRecord.setCreatedBy(userInfo.getUcDoctorId());

        try {
            // 设置互联网医院为活动的互联网医院
            if (dto.getActivityTemplateId() != 0L) {
                ActivityTemplateBO template = activityTemplateService.getActivityTemplateInfoById(dto.getActivityTemplateId());
                if (template != null && template.getAgencyId() != null) {
                    activityRecord.setAgencyId(template.getAgencyId());
                }
            }
            // 如果医生姓名为空则重新查一次
            if (StringUtils.isEmpty(activityRecord.getDoctorName())) {
                Result<DoctorVO> doctorVOResult = doctorFacade.selectById(activityRecord.getDoctorId());
                if (doctorVOResult.isSuccess() && doctorVOResult.getData() != null) {
                    activityRecord.setDoctorName(doctorVOResult.getData().getName());
                }
            }
        } catch (Exception e) {
            log.info("设置互联网医院或查询医生姓名异常");
        }
//        activityService.save(activityRecord);

        List<ActivityRecord> list = activityService.list(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, activityRecord.getSerialNumber()));
        if (CollectionUtils.isNotEmpty(list)){
            activityRecord.setId(list.get(0).getId());
            activityService.updateById(activityRecord);
        }else {
            activityService.save(activityRecord);
        }

        /*LambdaUpdateWrapper<ActivityRecord> update = new LambdaUpdateWrapper<>();
        update.eq(ActivityRecord::getSerialNumber, activityRecord.getSerialNumber());
        activityService.saveOrUpdate(activityRecord, update);*/
        return activityRecord;
    }

    private boolean effectActivity(ActivityTemplateBO templateInfo) {
        if (templateInfo != null && templateInfo.getTemplateStatus() == PrescriptionConstant.NORMAL_STATUS) {
            Date now = new Date();
            Date end = DateUtil.addDays(templateInfo.getEndTime(), 1);
            return end.after(now) && templateInfo.getBeginTime().before(now);
        }
        return false;
    }


    @Override
    public List checkSurvey(List<String> caseIds) {
        List<String> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(caseIds)){
            return result;
        }
        LambdaQueryWrapper<DrMedicationRecomOffline> query = Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .in(DrMedicationRecomOffline::getOfflineCaseId, caseIds);
        List<DrMedicationRecomOffline> list = this.list(query);
        if (CollectionUtils.isEmpty(list)){
            return result;
        }
        Map<String, DrMedicationRecomOffline> offlineMap = list.stream().collect(Collectors.toMap(DrMedicationRecomOffline::getSerialNumber, Function.identity()));
        List<String> serialNumbers = list.stream().map(DrMedicationRecomOffline::getSerialNumber).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(serialNumbers)){
            //根据线下处方编号查询是否添加或随访计划
            List<FollowUpPlanVO> planVOS = serialNumbers.stream().map(s -> {
                FollowUpPlanVO planVO = followupServiceApi.getDaPlanId(s).getData();
                return planVO;
            }).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(planVOS)){
                //返回生成随访计划的线下病历
                List<String> followUpPlan = planVOS.stream().filter(followUpPlanVO -> Objects.nonNull(followUpPlanVO.getId())).map(FollowUpPlanVO::getSerialNumber).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(followUpPlan)){
                    followUpPlan.stream().map(serialNumber -> result.add(offlineMap.get(serialNumber).getOfflineCaseId())).collect(Collectors.toList());
                }
            }
        }
        return result;
    }

    @Override
    public List<Long> getOfflinePatientIdArchiveListByDoctorId(Long doctorId) {
        return this.baseMapper.getOfflinePatientIdArchiveListByDoctorId(doctorId);
    }

    @Override
    public List<RecomMaxEndTimeVO> getOfflineDrugByDoctorIdAndDate(Long doctorId) {
        List<RecomMaxEndTimeVO> recomMaxEndTimeVOList = this.baseMapper.getOfflineDrugByDoctorIdAndDate(doctorId);
        log.info("线下处方查询患者用药到期时间:{}", recomMaxEndTimeVOList);
        return recomMaxEndTimeVOList;
    }

    @Override
    public String getSerialNumber(PresOfflineSubmitDTO param) {
        LambdaQueryWrapper<DrMedicationRecomOffline> query = Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .eq(DrMedicationRecomOffline::getOfflineCaseId, param.getOfflineCaseId());
        DrMedicationRecomOffline offline = this.getOne(query);
        if(offline!=null){
           return offline.getSerialNumber();
        }
        return "";
    }

    @Override
    public List<MedicationDealDTO> getInitMedicationOffRecomListByDate(String startDate, String endDate) {
        List<MedicationDealDTO> list = this.baseMapper.getInitMedicationOffRecomListByDate(startDate, endDate);
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(MedicationDealDTO::buildBusinessId);
        }
        return list;
    }

    @Override
    public DrMedicationRecomOffline getPresById(Long id) {
        AssertUtils.notTrue(id == null, "处方id不能为空");
        return this.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getId, id));
    }

    @Override
    public DrMedicationRecomOffline getOfflinePrescriptionByOfflineCaseId(String offlineCaseId) {
        AssertUtils.notTrue(offlineCaseId == null, "处方id不能为空");
        return this.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getOfflineCaseId, offlineCaseId));
    }

}
