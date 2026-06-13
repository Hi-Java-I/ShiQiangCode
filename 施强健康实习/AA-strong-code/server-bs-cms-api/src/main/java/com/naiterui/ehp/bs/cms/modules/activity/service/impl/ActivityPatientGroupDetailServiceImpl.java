package com.naiterui.ehp.bs.cms.modules.activity.service.impl;


import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanRecomDetailVO;
import com.drstrong.health.followup.remote.domain.vo.SurveySendDaVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateDiagnosis;
import com.naiterui.ehp.bs.cms.modules.activity.dto.*;
import com.naiterui.ehp.bs.cms.modules.activity.excel.ExcelCellWidthStyleStrategy;
import com.naiterui.ehp.bs.cms.modules.activity.mapper.ActivityGroupPatientDetailMapper;
import com.naiterui.ehp.bs.cms.modules.activity.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateDiagnosisService;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import com.naiterui.ehp.bs.cms.modules.activity.service.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupInfoExcelVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupInfoVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecomDetail;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.MedicationRecomDetailMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicationRecomService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySend;
import com.naiterui.ehp.bs.cms.modules.survey.mapper.SurveySendMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.PatientMapper;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorBaseInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientBaseInfoVO;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 临观分组详情表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-03-28
 */
@Service
public class ActivityPatientGroupDetailServiceImpl extends ServiceImpl<ActivityGroupPatientDetailMapper, ActivityGroupPatientDetail> implements IActivityGroupPatientDetailService {

    @Resource
    private ActivityTemplateMapper activityTemplateMapper;

    @Resource
    private ActivityGroupPatientDetailMapper activityGroupPatientDetailMapper;

    @Resource
    private ActivityTemplateService activityTemplateService;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Resource
    private IMedicationRecomService medicationRecomService;

    @Resource
    private MedicationRecomDetailMapper medicationRecomDetailMapper;

    @Resource
    private PatientFacade patientFacade;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private ActivityTemplateDiagnosisService activityTemplateDiagnosisService;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Resource
    private SurveySendMapper surveySendMapper;

    @Value("${strong.storage.config.domain}")
    private String baseUrl;

    @Override
    public PageResult<ActivityGroupInfoVO> listActivityGroup(ActivityGroupListDTO activityGroupListDTO) {
        Page<Long> pageParam = new Page<>(activityGroupListDTO.getPageNo(), activityGroupListDTO.getPageSize());
        ActivityTemplate activityTemplate = activityTemplateService.getActivityTemplateById(activityGroupListDTO.getActivityTemplateId());
        IPage<ActivityGroupInfoVO> vos = activityGroupPatientDetailMapper.listActivityGroup(pageParam, activityGroupListDTO);
        if (CollectionUtils.isNotEmpty(vos.getRecords())) {
            List<ActivityTemplateDiagnosis> diagnosisListByTemplateIdList = activityTemplateDiagnosisService.getDiagnosisListByTemplateIdList(vos.getRecords().stream().map(ActivityGroupInfoVO::getActivityTemplateId).distinct().collect(Collectors.toList()));
            Map<Long, List<String>> diagnosisMap = diagnosisListByTemplateIdList.stream().collect(Collectors.groupingBy(ActivityTemplateDiagnosis::getActivityTemplateId, Collectors.mapping(ActivityTemplateDiagnosis::getDiagnosisName, Collectors.toList())));
            List<Long> patientIdList = Optional.ofNullable(vos.getRecords()).orElse(Collections.emptyList()).stream().map(ActivityGroupInfoVO::getPatientId).collect(Collectors.toList());
            List<Long> ucpatientIdList = Optional.ofNullable(vos.getRecords()).orElse(Collections.emptyList()).stream().map(ActivityGroupInfoVO::getUcPatientId).collect(Collectors.toList());
            List<SurveySend> surveySendList = surveySendMapper.selectList(new LambdaQueryWrapper<SurveySend>().in(SurveySend::getPatientId, patientIdList)
                    .ne(SurveySend::getStatus, 1)
                    .ge(SurveySend::getWritingAt, com.drstrong.health.common.utils.DateUtil.formatDate(activityTemplate.getBeginTime(), com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT))
                    .lt(SurveySend::getWritingAt, com.drstrong.health.common.utils.DateUtil.formatDate(activityTemplate.getEndTime(), com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT)));
            Map<Long, List<SurveySend>> surveyMap = Optional.ofNullable(surveySendList).orElse(Lists.newArrayList()).stream().collect(Collectors.groupingBy(SurveySend::getPatientId));
            // 检查单信息
            List<CheckListDTO> checkListDTOList = activityTemplateMapper.listCheckListByPatientId(patientIdList, com.drstrong.health.common.utils.DateUtil.formatDate(activityTemplate.getBeginTime(), com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT),
            com.drstrong.health.common.utils.DateUtil.formatDate(activityTemplate.getEndTime(), com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT));
            Map<Long, List<CheckListDTO>> checkMap = Optional.ofNullable(checkListDTOList).orElse(Collections.emptyList()).stream().collect(Collectors.groupingBy(CheckListDTO::getPatientId));
            for (ActivityGroupInfoVO record : vos.getRecords()) {
                //判断患者入组期间是否填写过量表
                if (Objects.nonNull(surveyMap.get(record.getPatientId()))) {
                    List<SurveySend> sendList = surveyMap.get(record.getPatientId());
                    List<SurveySend> sends = sendList.stream().filter(s -> (s.getWritingAt().after(record.getJoinGroupTime()) && record.getGroupStatus() == 0) ||
                            (s.getWritingAt().after(record.getJoinGroupTime()) && Objects.nonNull(record.getQuitGroupTime()) && record.getQuitGroupTime().after(s.getWritingAt()) && record.getGroupStatus() == -1)).collect(Collectors.toList());
                    record.setFillInSurveyFlag(sends.size() > 0);
                }
                if (CollectionUtils.isNotEmpty(checkMap.get(record.getPatientId()))) {
                    //判断患者入组期间是否上传过检查单 || 是否上传了包含检查单的临观病例
                    record.setUploadCheckListFlag(Boolean.FALSE);
                    List<CheckListDTO> listDTOList = checkMap.get(record.getPatientId());
                    List<CheckListDTO> checkListDTOS = listDTOList.stream().filter(s -> (s.getUploadTime().after(record.getJoinGroupTime()) && record.getGroupStatus() == 0) ||
                            (s.getUploadTime().after(record.getJoinGroupTime()) && Objects.nonNull(record.getQuitGroupTime()) && record.getQuitGroupTime().after(s.getUploadTime()) && record.getGroupStatus() == -1)).collect(Collectors.toList());
                    if (checkListDTOS.size() > 0) {
                        record.setUploadCheckListFlag(Boolean.TRUE);
                    }
                    if (!record.getUploadCheckListFlag()) {
                        List<ActivityDiseaseVO> activityDiseaseList = activityTemplateMapper.getActivityDiseaseList(record.getUcPatientId(), activityTemplate.getId());
                        if (CollectionUtils.isNotEmpty(activityDiseaseList) && CollectionUtils.isNotEmpty(activityDiseaseList.stream().filter(s -> (record.getGroupStatus() == 0 && s.getUploadTime().isAfter(DateUtil.toLocalDateTime(record.getJoinGroupTime()).minusSeconds(10))
                                || (record.getGroupStatus() == 1 && s.getUploadTime().isAfter(DateUtil.toLocalDateTime(record.getJoinGroupTime()).minusSeconds(10)) && s.getUploadTime().isBefore(DateUtil.toLocalDateTime(record.getQuitGroupTime()))))).collect(Collectors.toList()))) {
                            record.setUploadCheckListFlag(Boolean.TRUE);
                        }
                    }
                }
                //活动诊断
                record.setDiagnosisList(diagnosisMap.get(record.getActivityTemplateId()));
            }
        }
        return new PageResult<>(vos.getRecords(), (int) vos.getTotal(), (int) vos.getSize(), (int) vos.getCurrent());
    }

    @Override
    public void exportActivityGroup(ActivityGroupListDTO request, HttpServletResponse response) {
        // 查询从库数据
        List<ActivityGroupInfoVO> vos = activityGroupPatientDetailMapper.listActivityGroupWithoutPage(request);
        AssertUtils.notTrue(CollectionUtils.isEmpty(vos), "导出数据为空，无法导出");
        List<Long> activityGroupPatientDetailIds = vos.stream().map(ActivityGroupInfoVO::getActivityGroupPatientDetailId).collect(Collectors.toList());
        List<ActivityGroupPatientDetailVO> activityGroupPatientDetailVOList = activityGroupPatientDetailService.detail(activityGroupPatientDetailIds);
        Map<Long, ActivityGroupPatientDetailVO> activityGroupPatientDetailVOMap = Optional.ofNullable(activityGroupPatientDetailVOList).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(ActivityGroupPatientDetailVO::getActivityGroupPatientDetailId, i -> i));
        Set<Long> reocmIdList = Optional.ofNullable(activityGroupPatientDetailVOList).orElse(Collections.emptyList()).stream().map(ActivityGroupPatientDetailVO::getPrescriptionId).collect(Collectors.toSet());
        List<Long> patientIdList1 = Optional.ofNullable(activityGroupPatientDetailVOList).orElse(Collections.emptyList()).stream().map(ActivityGroupPatientDetailVO::getPatientId).collect(Collectors.toList());
        List<MedicationRecomDetail> recoms = medicationRecomDetailMapper.selectList(new LambdaQueryWrapper<MedicationRecomDetail>().in(MedicationRecomDetail::getRecommendId, reocmIdList));
        Map<Long, List<MedicationRecomDetail>> recomListMap = recoms.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
        Map<Long, MedicationRecom> medicationRecomMap = Optional.ofNullable(medicationRecomService.listByIds(reocmIdList)).orElse(Collections.emptyList()).stream().collect(Collectors.toMap(MedicationRecom::getId, i -> i));
        // 量表信息
        List<SurveyDTO> surveyDTOS = activityTemplateMapper.listSurveyDTOtByPatientIdList(patientIdList1);
        Map<Long, List<SurveyDTO>> sutveryMap = Optional.ofNullable(surveyDTOS).orElse(Collections.emptyList()).stream().collect(Collectors.groupingBy(SurveyDTO::getPatientId));
        // 检查单信息
        List<CheckListDTO> checkListDTOS = activityTemplateMapper.listCheckListByPatientIdList(patientIdList1, (baseUrl + "/"));
        Map<Long, List<CheckListDTO>> checkMap = Optional.ofNullable(checkListDTOS).orElse(Collections.emptyList()).stream().collect(Collectors.groupingBy(CheckListDTO::getPatientId));
        for (ActivityGroupInfoVO vo : vos) {
            ActivityGroupPatientDetailVO activityGroupPatientDetailVO = activityGroupPatientDetailVOMap.get(vo.getActivityGroupPatientDetailId());
            List<CheckListDTO> checklistSimpleVOS = checkMap.get(vo.getPatientId());
            // 构建检查单字符串
            List<String> checklistInfosStrList = new ArrayList<>();
            Optional.ofNullable(checklistSimpleVOS).orElse(Collections.emptyList()).forEach(i -> {
                StringBuffer checklistInfosStr = new StringBuffer("");
                if (StringUtils.isNotBlank(i.getAnswerDetail())) {
                    checklistInfosStr.append(i.getUploadTime() != null ? DateUtil.format(i.getUploadTime(), "yyyy-MM-dd HH:mm:ss") : "--").append("/").append(i.getAnswerDetail() != null ? i.getAnswerDetail() : "").append("\n\t");
                    if (StringUtils.isNotBlank(checklistInfosStr.toString())) {
                        checklistInfosStrList.add(checklistInfosStr.toString());
                    }
                }
            });
            vo.setChecklistInfosStr(checklistInfosStrList);
            // 构建量表
            List<SurveyDTO> surveySendDaVos = sutveryMap.get(vo.getPatientId());
            List<String> surveySendDaVosList = new ArrayList<>();
            Optional.ofNullable(surveySendDaVos).orElse(Collections.emptyList()).forEach(i -> {
                StringBuffer stringBuffer = new StringBuffer("");
                stringBuffer.append(i.getWritingAt() != null ? DateUtil.format(i.getWritingAt(), "yyyy-MM-dd HH:mm:ss") : "--").append("/").append(i.getName()).append("/");
                stringBuffer.append(i.getAnswerDetail());
                stringBuffer.append(i.getSurveyScore() != null ? i.getSurveyScore() : "");
                stringBuffer.append("\n\t");
                if (StringUtils.isNotBlank(stringBuffer.toString())) {
                    surveySendDaVosList.add(stringBuffer.toString());
                }
            });
            vo.setSurveySendDaVosStr(surveySendDaVosList);
            vo.setPrescriptionRecomName(activityGroupPatientDetailVO.getPrescriptionRecomName());
            //患者在组状态：0-正常，1-到期退组，2-医生移除组，3-下架退组，4-发起售后退组，5-医助移除组，6-运营人员移除组"
            switch (activityGroupPatientDetailVO.getGroupStatus()) {
                case 1:
                    vo.setGroupStatusReasonStr("到期退组");
                    break;
                case 2:
                    vo.setGroupStatusReasonStr("医生移除组");
                    break;
                case 3:
                    vo.setGroupStatusReasonStr("下架退组");
                    break;
                case 4:
                    vo.setGroupStatusReasonStr("发起售后退组");
                    break;
                case 5:
                    vo.setGroupStatusReasonStr("医助移除组");
                    break;
                case 6:
                    vo.setGroupStatusReasonStr("运营人员移除组");
                    break;
                case 0:
                default:
                    vo.setGroupStatusReasonStr(""); // 设置默认情况下的组状态原因
                    break;
            }
            if (activityGroupPatientDetailVO.getPrescriptionId() != null) {
                List<MedicationRecomDetail> medicationRecomDetails = recomListMap.get(activityGroupPatientDetailVO.getPrescriptionId());
                MedicationRecom medicationRecom = medicationRecomMap.get(activityGroupPatientDetailVO.getPrescriptionId());
                vo.setDiagnosis(medicationRecom != null ? medicationRecom.getDiagnosis() : "");
                vo.setSkuNameListStr(medicationRecomDetails.stream().map(recomSku -> recomSku.getName() + " 数量:" + recomSku.getQuantity()).collect(Collectors.joining("\n\t")));
            }

            try {
                Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectBDByOldDoctorId(vo.getDoctorId());
                if (bsUserInfoVOResult.isSuccess() || bsUserInfoVOResult.getData() != null) {
                    vo.setBdInfoStr(bsUserInfoVOResult.getData().getUserName() + "/" + bsUserInfoVOResult.getData().getErpId());
                }
            } catch (Exception e) {
                log.error("获取BD信息失败 e:{}", e);
            }
        }
        try {
            List<Long> patientIdList = vos.stream().map(ActivityGroupInfoVO::getPatientId).filter(Objects::nonNull).collect(Collectors.toList());
            Result<List<PatientVO>> result = patientFacade.selectByPatientIds(patientIdList);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                Map<Long, PatientVO> patientVOMap = result.getData().stream().collect(Collectors.toMap(PatientVO::getId, i -> i));
                for (ActivityGroupInfoVO i : vos) {
                    PatientVO patientVO = patientVOMap.get(i.getPatientId());
                    i.setPatientName(i.getPatientName() + "/" + patientVO.getId() + "/" + (patientVO.getAge() != null ? String.valueOf(patientVO.getAge()) : "--"));
                }
            }
        } catch (Exception e) {
            log.error("获取患者信息失败 e:{}", e);
        }
        // vo转成写excel的vo
        List<ActivityGroupInfoExcelVO> excelVOS = vos.stream().map(this::activityGroupInfoVOToExcelVO).collect(Collectors.toList());
        String activityTemplateName = vos.get(0).getActivityTemplateName();
        converterExcel(excelVOS, request, response, activityTemplateName);
    }

    private void converterExcel(List<ActivityGroupInfoExcelVO> dataList, ActivityGroupListDTO request, HttpServletResponse response, String activityTemplateName) {
        ExcelCellWidthStyleStrategy excelCellWidthStyleStrategy = new ExcelCellWidthStyleStrategy();
        List<List<String>> content = new ArrayList<>();
        List<List<String>> headerRow1 = new ArrayList<>();
        headerRow1.add(Collections.singletonList("智能套餐名称"));
        headerRow1.add(Collections.singletonList("处方详情"));
        headerRow1.add(Collections.singletonList("诊断"));
        headerRow1.add(Collections.singletonList("处方购买/上传病历时间"));
        headerRow1.add(Collections.singletonList("患者姓名/平台昵称/ID/年龄(岁)"));
        headerRow1.add(Collections.singletonList("医生姓名/医生ID"));
        headerRow1.add(Collections.singletonList("BD姓名/erpSn"));
        headerRow1.add(Collections.singletonList("出入组状态"));
        headerRow1.add(Collections.singletonList("入组时间"));
        headerRow1.add(Collections.singletonList("退组时间"));
        headerRow1.add(Collections.singletonList("入组符合"));
        headerRow1.add(Collections.singletonList("病历状态"));

        int surveySendDaVosStrSize = 0;
        for (ActivityGroupInfoExcelVO data : dataList) {
            surveySendDaVosStrSize = Math.max(surveySendDaVosStrSize, data.getSurveySendDaVosStr().size());
        }

        for (int i = 0; i < surveySendDaVosStrSize; i++) {
            headerRow1.add(Collections.singletonList("提交量表时间/量表名称/量表结果分值" + (i + 1)));
        }

        int checklistInfosStrSize = 0;
        for (ActivityGroupInfoExcelVO data : dataList) {
            checklistInfosStrSize = Math.max(checklistInfosStrSize, data.getChecklistInfosStr().size());
        }

        for (int i = 0; i < checklistInfosStrSize; i++) {
            headerRow1.add(Collections.singletonList("提交检查单时间/图片" + (i + 1)));
        }
        for (ActivityGroupInfoExcelVO data : dataList) {
            List<String> row = new ArrayList<>();
            row.add(data.getPrescriptionRecomName());
            row.add(data.getSkuNameListStr());
            row.add(data.getDiagnosis());
            row.add(data.getPurchaseTime() != null ? DateUtil.format(data.getPurchaseTime(), "yyyy-MM-dd HH:mm:ss") : "");
            row.add(data.getPatientName());
            row.add(data.getDoctorName() + "/" + String.valueOf(data.getDoctorId()));
            row.add(data.getBdInfoStr());
            row.add(StringUtils.isNotBlank(data.getGroupStatusReasonStr()) ? data.getGroupStatusStr() + ":" + data.getGroupStatusReasonStr() : data.getGroupStatusStr());
            row.add(data.getJoinGroupTime() != null ? DateUtil.format(data.getJoinGroupTime(), "yyyy-MM-dd HH:mm:ss") : "");
            row.add(data.getQuitGroupTime() != null ? DateUtil.format(data.getJoinGroupTime(), "yyyy-MM-dd HH:mm:ss") : "");
            row.add(data.getEffectiveStr());
            row.add(data.getCaseStatusStr());
            List<String> surveySendDaVosStr = data.getSurveySendDaVosStr();
            for (int i = 0; i < surveySendDaVosStrSize; i++) {
                if (i < surveySendDaVosStr.size()) {
                    row.add(surveySendDaVosStr.get(i));
                } else {
                    row.add("");
                }
            }
            List<String> checklistInfosStr = data.getChecklistInfosStr();
            for (int i = 0; i < checklistInfosStrSize; i++) {
                if (i < checklistInfosStr.size()) {
                    row.add(checklistInfosStr.get(i));
                } else {
                    row.add("");
                }
            }
            content.add(row);
        }
        // 处理中文乱码并写入数据
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        try {
            String fileName = URLEncoder.encode("临观组：" + activityTemplateName, "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream())
                    .head(headerRow1)
                    .registerWriteHandler(excelCellWidthStyleStrategy)
                    .sheet(activityTemplateName)
                    .doWrite(content);
        } catch (IOException ignored) {

        }
    }

    private ActivityGroupInfoExcelVO activityGroupInfoVOToExcelVO(ActivityGroupInfoVO activityGroupInfoVO) {
        ActivityGroupInfoExcelVO excelVO = new ActivityGroupInfoExcelVO();
        excelVO.setPrescriptionRecomName(activityGroupInfoVO.getPrescriptionRecomName());
        excelVO.setDiagnosis(activityGroupInfoVO.getDiagnosis());
        excelVO.setSkuNameListStr(activityGroupInfoVO.getSkuNameListStr());
        excelVO.setDoctorId(activityGroupInfoVO.getDoctorId());
        excelVO.setDoctorName(activityGroupInfoVO.getDoctorName());
        excelVO.setPatientId(activityGroupInfoVO.getPatientId());
        excelVO.setPatientName(activityGroupInfoVO.getPatientName());
        excelVO.setJoinGroupTime(activityGroupInfoVO.getJoinGroupTime());
        excelVO.setPurchaseTime(activityGroupInfoVO.getPurchaseTime());
        excelVO.setBdInfoStr(activityGroupInfoVO.getBdInfoStr());
        excelVO.setQuitGroupTime(activityGroupInfoVO.getGroupStatus() == -1 ? activityGroupInfoVO.getQuitGroupTime() : null);
        excelVO.setGroupStatusStr(activityGroupInfoVO.getGroupStatus() == 0 ? "进行中" : "已退组");
        excelVO.setGroupStatusReasonStr(activityGroupInfoVO.getGroupStatusReasonStr());
        excelVO.setActivityStatusStr(activityGroupInfoVO.getActivityStatus() == 0
                ? "未开始" : (activityGroupInfoVO.getActivityStatus() == 1
                ? "进行中" : (activityGroupInfoVO.getActivityStatus() == 2
                ? "已结束" : "已下架")));
        excelVO.setCaseStatusStr(activityGroupInfoVO.getCaseStatus() == 0
                ? "有效" : (activityGroupInfoVO.getCaseStatus() == 1
                ? "无效" : "待判定"));
        excelVO.setEffectiveStr(activityGroupInfoVO.getEffective() == 0
                ? "已入组" : (activityGroupInfoVO.getEffective() == 1
                ? "未符合入组" : "待判定"));
        excelVO.setChecklistInfosStr(activityGroupInfoVO.getChecklistInfosStr());
        excelVO.setSurveySendDaVosStr(activityGroupInfoVO.getSurveySendDaVosStr());
        return excelVO;
    }

    @Override
    public ActivityGroupPatientDetailVO detail(Long activityGroupPatientDetailId) {
        ActivityGroupPatientDetail detail = this.getById(activityGroupPatientDetailId);
        AssertUtils.notNull(detail, "临观详情id错误");
        // 查询处方 随访相关信息
        ActivityGroupPatientDetailVO vo = getRecomAndFollowupInfo(detail);
        // 查询组相关信息
        setActivityGroupInfo(detail, vo);
        vo.setSurveySendDaVos(Optional.ofNullable(vo.getSurveySendDaVos()).orElse(Collections.emptyList()).stream().sorted(Comparator.comparing(SurveySendDaVO::getSurveySendId).reversed()).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public List<ActivityGroupPatientDetailVO> detail(List<Long> activityGroupPatientDetailIdList) {
        List<ActivityGroupPatientDetail> detailList = this.listByIds(activityGroupPatientDetailIdList);
        // 查询处方 随访相关信息
        List<ActivityGroupPatientDetailVO> voList = getRecomAndFollowupInfo(detailList);
        Map<Long, ActivityGroupPatientDetail> activityGroupPatientDetailVOMap = detailList.stream().collect(Collectors.toMap(ActivityGroupPatientDetail::getId, i -> i));
        for (ActivityGroupPatientDetailVO vo : voList) {
            ActivityGroupPatientDetail detail = activityGroupPatientDetailVOMap.get(vo.getActivityGroupPatientDetailId());
            if (detail != null) {
                // 查询组相关信息
                setActivityGroupInfo(detail, vo);
                vo.setSurveySendDaVos(Optional.ofNullable(vo.getSurveySendDaVos()).orElse(Collections.emptyList()).stream().sorted(Comparator.comparing(SurveySendDaVO::getSurveySendId).reversed()).collect(Collectors.toList()));
            }
        }
        return voList;
    }

    private List<ActivityGroupPatientDetailVO> getRecomAndFollowupInfo(List<ActivityGroupPatientDetail> detailList) {
        if (CollectionUtils.isEmpty(detailList)) {
            return new ArrayList<>();
        }
        List<ActivityGroupPatientDetailVO> r = new ArrayList<>();
        List<Long> noSerialNumber = detailList.stream().map(ActivityGroupPatientDetail::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(noSerialNumber)) {
            r.addAll(activityTemplateMapper.getBaseActivityGroupPatientDetailVO(noSerialNumber));
        }
        return r;
    }

    private ActivityGroupPatientDetailVO getRecomAndFollowupInfo(ActivityGroupPatientDetail detail) {
        if (StrUtil.isEmpty(detail.getSerialNumber())) {
            // 没有处方编号时返回空 查询一些基础信息
            return getBaseActivityGroupPatientDetailVO(detail);
        }
        CommonResponse<FollowUpPlanRecomDetailVO> response = followupServiceApi.cmsActivityGroupDetail(detail.getSerialNumber(), null, null);
        AssertUtils.notTrue(response == null || !response.isSuccess(), "查询处方相关信息失败");
        return BeanMapper.map(response.getData(), ActivityGroupPatientDetailVO.class);
    }

    private ActivityGroupPatientDetailVO getBaseActivityGroupPatientDetailVO(ActivityGroupPatientDetail detail) {
        ActivityGroupPatientDetailVO vo = new ActivityGroupPatientDetailVO();
        ActivityTemplate template = activityTemplateService.getById(detail.getActivityTemplateId());
        PatientBaseInfoVO patientBaseInfoVO = patientMapper.get(detail.getPatientId());
        DoctorBaseInfoVO doctorBaseInfoVO = doctorMapper.getById(detail.getDoctorId());
        vo.setActivityTemplateId(detail.getActivityTemplateId())
                .setActivityTemplateName(template.getActivityTemplateName())
                .setDoctorId(detail.getDoctorId())
                .setPatientId(detail.getPatientId())
                .setUcDoctorId(detail.getUcDoctorId())
                .setUcPatientId(detail.getUcPatientId())
                .setPatientName(patientBaseInfoVO == null ? "" : (StrUtil.isEmpty(patientBaseInfoVO.getName())
                        ? patientBaseInfoVO.getNickName() : patientBaseInfoVO.getName()))
                .setDoctorName(doctorBaseInfoVO == null ? "" : doctorBaseInfoVO.getName())
                .setGender(patientBaseInfoVO == null ? null : patientBaseInfoVO.getGender());
        return vo;
    }

    private ActivityGroupPatientDetailVO setActivityGroupInfo(ActivityGroupPatientDetail detail, ActivityGroupPatientDetailVO vo) {
        vo.setActivityGroupPatientDetailId(detail.getId())
                .setEffective(detail.getEffective())
                .setCaseStatus(detail.getCaseStatus())
                .setGroupStatus(detail.getGroupStatus())
                // 当有历史 数据没处理时（默认2000-01-01 00:00:00） 取创建时间
                .setJoinGroupTime(getJoinGroupTime(detail.getJoinGroupAt(), detail.getCreatedAt()));
        if (detail.getGroupStatus() != 0) {
            vo.setQuitGroupTime(detail.getQuitGroupAt());
        }
        return vo;
    }

    private Date getJoinGroupTime(Date joinGroupAt, Date createdAt) {
        // 查询活动状态
        Date defaultDate = null;
        try {
            defaultDate = new SimpleDateFormat("yyyy").parse("2010");
        } catch (ParseException ignored) {

        }
        return joinGroupAt.after(defaultDate) ? joinGroupAt : createdAt;
    }

    @Override
    public void statusEffectiveUpdate(ActivityGroupEffectiveUpdateDTO activityGroupEffectiveUpdateDTO) {
        this.update(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getId, activityGroupEffectiveUpdateDTO.getActivityGroupDetailId())
                .set(ActivityGroupPatientDetail::getEffective, activityGroupEffectiveUpdateDTO.getEffectiveStatus())
                .set(ActivityGroupPatientDetail::getChangedBy, UserUtils.getUser().getId()));
    }

    @Override
    public void statusCaseUpdate(ActivityGroupCaseUpdateDTO activityGroupCaseUpdateDTO) {
        this.update(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getId, activityGroupCaseUpdateDTO.getActivityGroupDetailId())
                .set(ActivityGroupPatientDetail::getCaseStatus, activityGroupCaseUpdateDTO.getCaseStatus())
                .set(ActivityGroupPatientDetail::getChangedBy, UserUtils.getUser().getId()));
    }

    @Override
    public void statusGroupRemove(ActivityGroupRemoveDTO activityGroupRemoveDTO) {
        ActivityGroupPatientDetail detail = this.getById(activityGroupRemoveDTO.getActivityGroupDetailId());
        AssertUtils.notNull(detail, "未查询到该临观组记录");
        AssertUtils.notTrue(detail.getGroupStatus() != 0, "患者已不再临观组，不能重复移出");
        List<ActivityGroupPatientDetail> activityGroupPatientDetailList = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getId, activityGroupRemoveDTO.getActivityGroupDetailId())
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));
        List<String> serialNumberList = activityGroupPatientDetailList.stream().map(ActivityGroupPatientDetail::getSerialNumber).collect(Collectors.toList());
        this.update(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getId, activityGroupRemoveDTO.getActivityGroupDetailId())
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .set(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.CMS_EXIT_GROUP_STATUS)
                .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                .set(ActivityGroupPatientDetail::getChangedBy, UserUtils.getUser().getId()));
        followupServiceApi.batchDaCancelFollowUpPlan(serialNumberList);
    }

    @Override
    public com.drstrong.health.common.model.PageResult<ActivityDiseaseVO> getActivityDiseasePage(Long patientUcId, Integer pageNo, Integer pageSize) {
        return prescriptionFeignClient.getActivityDiseasePage(patientUcId, pageNo, pageSize);
    }
}
