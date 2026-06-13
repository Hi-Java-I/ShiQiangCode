package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.emr.dto.HealthInfoDTO;
import com.naiterui.ehp.bs.emr.entity.mysql.LifeStyleRecord;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;
import com.naiterui.ehp.bs.emr.enums.AllergyEnum;
import com.naiterui.ehp.bs.emr.enums.DiseaseEnum;
import com.naiterui.ehp.bs.emr.enums.DiseaseHistoryTypeEnum;
import com.naiterui.ehp.bs.emr.enums.SurgicalOperationEnum;
import com.naiterui.ehp.bs.emr.manage.DataCompleteManage;
import com.naiterui.ehp.bs.emr.mapper.PhrHealthInfoMapper;
import com.naiterui.ehp.bs.emr.service.ILifeStyleRecordService;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.IPhrHealthInfoService;
import com.naiterui.ehp.bs.emr.vo.health.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 患者健康信息 服务实现类
 * </p>
 *
 * @author zws
 * @since 2022-04-08
 */
@Service
@Slf4j
public class PhrHealthInfoServiceImpl extends ServiceImpl<PhrHealthInfoMapper, PhrHealthInfo> implements IPhrHealthInfoService {

    @Autowired
    private ILifeStyleRecordService lifeStyleRecordService;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ILogService logService;

    @Value("${private.group.offlineCase.message:true}")
    private Boolean privateGroupOfflineCaseMsg;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private DataCompleteManage dataCompleteManage;

    @Override
    public HealthInfoVO getPatientHealthInfo(Long ucPatientId){
        //获取健康档案信息
        PhrHealthInfo phrHealthInfo = this.baseMapper.selectOne(PhrHealthInfo.buildPhrHealthInfoWrapperByUcPatientId(ucPatientId));
        if (Objects.isNull(phrHealthInfo)){
            return null;
        }
        HealthInfoVO resultVO = new HealthInfoVO();
        BeanUtils.copyProperties(phrHealthInfo, resultVO);
        return resultVO;
    }


    @Override
    public CommonResponse<HealthInfoVO> getPatientHealthInfoDetail(Long ucPatientId) {
        HealthInfoVO resultVO = new HealthInfoVO();
        if (ucPatientId == null) {
            // 返回病史信息
            return CommonResponse.success(resultVO);
        }

        //获取健康档案信息
        PhrHealthInfo phrHealthInfo = this.baseMapper.selectOne(PhrHealthInfo.buildPhrHealthInfoWrapperByUcPatientId(ucPatientId));
        if (phrHealthInfo == null) {
            // 返回病史信息
            return CommonResponse.success(resultVO);
        }

        //获取患者生活方式信息
        LifeStyleRecord lifeStyle = lifeStyleRecordService.getOne(LifeStyleRecord.buildLifeStyleRecordWrapperByUcPatientId(ucPatientId));
        if (lifeStyle != null) {
            BeanUtils.copyProperties(lifeStyle, resultVO);
        }
        // 放最后，防止健康档案id属性被上个copy覆盖
        BeanUtils.copyProperties(phrHealthInfo, resultVO);
        return CommonResponse.success(resultVO);
    }


    @Override
    public CommonResponse<PatientHealthInfoVO> getPatientHealthInfoDetailByUcPatientId(String ucPatientIdString) {
        PatientHealthInfoVO patientHealthInfoVO = new PatientHealthInfoVO();
        if (CharSequenceUtil.isBlank(ucPatientIdString)) {
            // 返回患者健康档案信息
            return CommonResponse.success(patientHealthInfoVO);
        }
        Long ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientIdString);

        //获取健康档案信息
        CommonResponse<HealthInfoVO> patientHealthInfoDetail = this.getPatientHealthInfoDetail(ucPatientId);
        if (patientHealthInfoDetail.isSuccess()) {
            HealthInfoVO healthInfoVO = patientHealthInfoDetail.getData();
            BeanUtils.copyProperties(healthInfoVO, patientHealthInfoVO);
        }

        //获取患者信息
        PatientVO patientVO = this.getPatientVoByUcUserId(ucPatientId);
        patientHealthInfoVO.fillByPatientVO(patientVO);

        return CommonResponse.success(patientHealthInfoVO);
    }

    /**
     * 通过ucUserId获取患者信息
     */
    private PatientVO getPatientVoByUcUserId(Long ucPatientId) {
        Result<PatientVO> patientVoResult = patientFacade.selectByUcUserId(ucPatientId);
        if (patientVoResult.isSuccess()) {
            return patientVoResult.getData();
        }
        return new PatientVO();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
    public CommonResponse<Long> saveOrUpdatePatientHealthInfo(HealthInfoDTO healthInfoDTO) {
        Long userId = UserUtil.getUserId();
        StringBuilder sb = new StringBuilder();
        PatientVO patientVO = new PatientVO();
        if (!checkBeforeSave(healthInfoDTO, patientVO, sb)) {
            return CommonResponse.fail(sb.toString());
        }
        PhrHealthInfo phrHealthInfo = new PhrHealthInfo();
        BeanUtils.copyProperties(healthInfoDTO, phrHealthInfo);

        phrHealthInfo.setCreatedBy(userId);
        phrHealthInfo.setChangedBy(userId);
        phrHealthInfo.setChangedAt(new Date());

        // 更新患者基本信息
        updatePatient(patientVO, healthInfoDTO);
        try {
            // 数据完善度统计
            dataCompleteManage.syncDataComplete(healthInfoDTO.getType(), healthInfoDTO.getUcPatientId(),userId, Collections.singletonList(phrHealthInfo),null);
        }catch (Exception e){
            log.error("数据完善度统计失败(基本信息/历史疾病) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}",healthInfoDTO.getUcPatientId(),userId,phrHealthInfo);
        }
        this.saveOrUpdate(phrHealthInfo);

        try {
            logService.pushPatientHealthInfoLog(phrHealthInfo, HealthLogConstant.CONTENT_HEALTH_INFORMATION, HealthArchivesActionTypeEnum.COMPILE.getActionType());
        } catch (Exception e) {
            log.info("保存或更新建档档案日志失败：{}", phrHealthInfo, e);
        }

        /**
         * 【全病程三期 去除此逻辑】
         */
//        if (Objects.nonNull(healthInfoDTO.getUcDoctorId()) &&
//                Objects.nonNull(healthInfoDTO.getCaseMessage()) &&
//                privateGroupOfflineCaseMsg &&
//                Objects.isNull(healthInfoDTO.getId())
//        ){
//            if(Objects.equals(healthInfoDTO.getCaseMessage(), YesNoEnum.YES.getValue())){
//                //发送线下病历消息
//                try {
//                    Long ucPatientId = healthInfoDTO.getUcPatientId();
//                    Long ucDoctorId = healthInfoDTO.getUcDoctorId();
//                    Map<String, Object> msgContentMap = new HashMap<>();
//                    msgContentMap.put("ucPatientId", ucPatientId);
//                    msgContentMap.put("ucDoctorId", ucDoctorId);
//                    CommonResponse<PrivateGroupVO> privateGroup = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
//                    PrivateGroupVO data = privateGroup.getData();
//                    imServiceApi.sendCustomMessageToGroupByAdmin(data.getGroupId(), String.valueOf(MsgTypeEnum.OFFLINE_CASE.getBusinessType()), msgContentMap);
//                } catch (Exception e) {
//                    log.error("患者注册发送线下病历消息异常 ucPatientId:{}", healthInfoDTO.getUcPatientId(), e);
//                }
//            }
//        }
        return CommonResponse.success(phrHealthInfo.getId());
    }

    private void updatePatient(PatientVO patientVO, HealthInfoDTO healthInfoDTO) {
        PatientBaseInfoDTO patientBaseInfoDTO = new PatientBaseInfoDTO();
        patientBaseInfoDTO.setId(patientVO.getId());
        patientBaseInfoDTO.setMaritalStatus(healthInfoDTO.getMarriage());
        patientBaseInfoDTO.setHeight(healthInfoDTO.getHeight());
        if (healthInfoDTO.getCityId() != null) {
            patientBaseInfoDTO.setCityId(healthInfoDTO.getCityId().intValue());
        }
        BigDecimal weight = healthInfoDTO.getWeight();
        if (weight != null) {
            patientBaseInfoDTO.setWeight(weight.intValue());
        }
        // 患者未认证，不更改性别、姓名、年龄
        if (Objects.equals(patientVO.getStatus(), 0)) {
            patientBaseInfoDTO.setName(healthInfoDTO.getPatientName());
            patientBaseInfoDTO.setGender(Objects.equals(healthInfoDTO.getGender(), 2) ? null : healthInfoDTO.getGender());
            patientBaseInfoDTO.setAge(healthInfoDTO.getAge());
        }
        patientFacade.updatePatientBaseInfo(patientBaseInfoDTO);
    }


    private boolean checkBeforeSave(HealthInfoDTO healthInfoDTO, PatientVO patient, StringBuilder sb) {
        if (healthInfoDTO == null) {
            sb.append("参数不能为null");
            return false;
        }
        Long ucPatientId = healthInfoDTO.getUcPatientId();
        Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIds(Arrays.asList(ucPatientId));
        if (listResult == null) {
            sb.append("不存在该患者");
            return false;
        }
        List<PatientVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            sb.append("不存在该患者");
            return false;
        }
        PatientVO tongluPatientVO = data.stream().filter(patientVO -> AgencyEnum.isTongLu(patientVO.getAgencyId())).findFirst().orElse(data.get(0));
        healthInfoDTO.setPatientId(tongluPatientVO.getId());
        patient.setId(tongluPatientVO.getId());
        patient.setStatus(tongluPatientVO.getStatus());
        return true;
    }

    @Override
    public CommonResponse<List<DiseaseHistoryVO>> listDiseaseHistory(Long ucPatientId) {
        List<DiseaseHistoryVO> resultList = buildDiseaseHistoryVOList();
        if (ucPatientId == null) {
            return CommonResponse.success(resultList);
        }
        Wrapper<PhrHealthInfo> healthInfoWrapper = Wrappers.<PhrHealthInfo>lambdaQuery()
                .eq(PhrHealthInfo::getUcPatientId, ucPatientId);
        PhrHealthInfo healthInfo = this.getOne(healthInfoWrapper);
        if (healthInfo != null) {
            resultList = resultList.stream().map(diseaseHistoryVO -> {
                if (DiseaseHistoryTypeEnum.MEDICAL.getName().equals(diseaseHistoryVO.getKey())) {
                    diseaseHistoryVO.setChooseValues(getStringList(healthInfo.getMedicalHistory()));
                    NameValueVO textInfo = diseaseHistoryVO.getTextInfo();
                    textInfo.setValue(healthInfo.getMedicalHistoryCustom());
                    diseaseHistoryVO.setTextInfo(textInfo);
                } else if (DiseaseHistoryTypeEnum.FAMILY.getName().equals(diseaseHistoryVO.getKey())) {
                    diseaseHistoryVO.setChooseValues(getStringList(healthInfo.getFamilyMedicalHistory()));
                    NameValueVO textInfo = diseaseHistoryVO.getTextInfo();
                    textInfo.setValue(healthInfo.getFamilyMedicalHistoryCustom());
                    diseaseHistoryVO.setTextInfo(textInfo);
                } else if (DiseaseHistoryTypeEnum.ALLERGY.getName().equals(diseaseHistoryVO.getKey())) {
                    diseaseHistoryVO.setChooseValues(getStringList(healthInfo.getAllergyHistory()));
                    NameValueVO textInfo = diseaseHistoryVO.getTextInfo();
                    textInfo.setValue(healthInfo.getAllergyHistoryCustom());
                    diseaseHistoryVO.setTextInfo(textInfo);
                } else if (DiseaseHistoryTypeEnum.SURGICAL_OPERATION.getName().equals(diseaseHistoryVO.getKey())) {
                    diseaseHistoryVO.setChooseValues(getStringList(healthInfo.getSurgicalOperationHistory()));
                    NameValueVO textInfo = diseaseHistoryVO.getTextInfo();
                    textInfo.setValue(healthInfo.getSurgicalOperationHistoryCustom());
                    diseaseHistoryVO.setTextInfo(textInfo);
                }
                return diseaseHistoryVO;
            }).collect(Collectors.toList());
        }
        return CommonResponse.success(resultList);
    }

    /**
     * 逗号分割字符串转字符List
     *
     * @param target
     * @return {@link List< String>}
     * @author lx
     * @date 2022/4/20 20:16
     */
    private List<String> getStringList(String target) {
        return Optional.ofNullable(target)
                .map(str -> str.split(","))
                .map(strArray -> Stream.of(strArray).collect(Collectors.toList()))
                .orElse(new ArrayList<>());
    }

    private static List<DiseaseHistoryVO> buildDiseaseHistoryVOList() {
        return Stream.of(DiseaseHistoryTypeEnum.values()).map(typeEnum -> {
            DiseaseHistoryVO diseaseHistoryVO = new DiseaseHistoryVO();
            diseaseHistoryVO.setName(typeEnum.getTitle());
            diseaseHistoryVO.setKey(typeEnum.getName());
            diseaseHistoryVO.setTextInfo(NameValueVO.builder().name(typeEnum.getCustomName()).build());
            List<NameValueVO> children = null;
            if (typeEnum == DiseaseHistoryTypeEnum.MEDICAL) {
                children = DiseaseEnum.getMedicalEnum().stream()
                        .map(allergyEnum -> NameValueVO.builder().name(allergyEnum.getDesc()).value(allergyEnum.getDesc()).build())
                        .collect(Collectors.toList());
            } else if (typeEnum == DiseaseHistoryTypeEnum.FAMILY) {
                children = DiseaseEnum.getFamilyMedicalEnum().stream()
                        .map(allergyEnum -> NameValueVO.builder().name(allergyEnum.getDesc()).value(allergyEnum.getDesc()).build())
                        .collect(Collectors.toList());
            } else if (typeEnum == DiseaseHistoryTypeEnum.SURGICAL_OPERATION) {
                children = Stream.of(SurgicalOperationEnum.values())
                        .map(allergyEnum -> NameValueVO.builder().name(allergyEnum.getDesc()).value(allergyEnum.getDesc()).build())
                        .collect(Collectors.toList());
            } else if (typeEnum == DiseaseHistoryTypeEnum.ALLERGY) {
                children = Stream.of(AllergyEnum.values())
                        .map(allergyEnum -> NameValueVO.builder().name(allergyEnum.getDesc()).value(allergyEnum.getDesc()).build())
                        .collect(Collectors.toList());
            }
            diseaseHistoryVO.setChildren(children);
            return diseaseHistoryVO;
        }).collect(Collectors.toList());
    }

    @Override
    public CommonResponse<PartPatientVO> getPatientInfo(Long ucPatientId) {
        //设置患者信息
        Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIds(Arrays.asList(ucPatientId));
        if (listResult == null || CollectionUtils.isEmpty(listResult.getData())) {
            return CommonResponse.fail("不存在该患者");
        }
        //如果有多个患者，则返回桐庐的患者
        PatientVO patient = listResult.getData().stream().filter(patientVO -> AgencyEnum.isTongLu(patientVO.getAgencyId())).findFirst().orElse(listResult.getData().get(0));
        PartPatientVO partPatientVO = new PartPatientVO();
        convertPatientVO(partPatientVO, patient);
        partPatientVO.setCityId(patient.getCityId() == null ? 0 : Long.valueOf(patient.getCityId()));

        PhrHealthInfo healthInfo = this.getOne(Wrappers.<PhrHealthInfo>lambdaQuery().eq(PhrHealthInfo::getUcPatientId, ucPatientId));
        if (healthInfo != null) {
            partPatientVO.setCityId(healthInfo.getCityId());
            partPatientVO.setRegion(healthInfo.getRegion());
            partPatientVO.setPregnant(healthInfo.getPregnant());
        }

        return CommonResponse.success(partPatientVO);
    }

    private void convertPatientVO(PartPatientVO partPatientVO, PatientVO patient) {
        partPatientVO.setAge(patient.getAge());
        partPatientVO.setGender(patient.getGender());
        partPatientVO.setHeight(patient.getHeight());
        partPatientVO.setWeight(patient.getWeight() == null ? null : BigDecimal.valueOf(patient.getWeight()));
        partPatientVO.setMarriage(patient.getMaritalStatus());
        partPatientVO.setUcPatientId(patient.getUcUserId());
        partPatientVO.setPatientId(patient.getId());
        partPatientVO.setPatientName(StringUtils.isEmpty(patient.getName())? patient.getNickName() : patient.getName());
    }


    public static void main(String[] args) {
        List<DiseaseHistoryVO> diseaseHistoryVOS = buildDiseaseHistoryVOList();
        System.out.println(diseaseHistoryVOS);
    }

    @Override
    public void sendPatientHealthInfo(Long ucPatientId, String groupId) {
        Map<String, Object> msgContentMap = new HashMap<>();
        msgContentMap.put("ucPatientId", ucPatientId);
//        msgContentMap.put("ucDoctorId", ucDoctorId);
        msgContentMap.put("caseMessage", YesNoEnum.YES.getValue());
        log.info("【发送健康信息IM消息, patientId：{},groupId：{}", ucPatientId, groupId);
        imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType()), msgContentMap);
    }
}
