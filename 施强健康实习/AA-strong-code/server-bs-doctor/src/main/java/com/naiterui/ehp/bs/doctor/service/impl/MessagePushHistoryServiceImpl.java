package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.dto.projectData.ClinicalDataDTO;
import com.drstrong.health.common.dto.projectData.ProjectDataDetailDTO;
import com.drstrong.health.common.enums.ClinicalDataStatisticsEnum;
import com.drstrong.health.common.enums.ProjectDataDeatilEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.response.projectData.ClinicalDataResponse;
import com.drstrong.health.common.response.projectData.ProjectDataDetailResponse;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.MessageContentExtendDao;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bs.doctor.dto.DoctorWeeklyRequest;
import com.naiterui.ehp.bs.doctor.enums.NoticeSystemTypeEnum;
import com.naiterui.ehp.bs.doctor.mapper.MessagePushHistoryMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.AssistantFeignPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.UcUserFacadePlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IMessagePushHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.filter.impl.Op;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/5/27 11:46
 */
@Service
@Slf4j
public class MessagePushHistoryServiceImpl extends ServiceImpl<MessagePushHistoryMapper, MessagePushHistory> implements IMessagePushHistoryService {

    @Resource
    private IDoctorService doctorService;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Value("${message.gnq.project.data.weekly.title}")
    private String projectDataWeeklyTitle;

    @Value("${message.gnq.project.data.weekly.content}")
    private String projectDataWeeklyContent;

    @Value("${message.gnq.clinical.data.weekly.title}")
    private String gnqClinicalDataWeeklyTitle;

    @Value("${message.gnq.clinical.data.weekly.content}")
    private String gnqClinicalDataWeeklyContent;

    @Value("${message.xslg.clinical.data.weekly.title}")
    private String xslgClinicalDataWeeklyTitle;

    @Value("${message.xslg.clinical.data.weekly.content}")
    private String xslgClinicalDataWeeklyContent;


    private static final String MESSAGE_CONTENT = "您已加入《%s》项目，<a href='{\"K\":\"projectNotice\"}'>点击查看项目详情。</a>";
    private static final String MESSAGE_TITLE = "【%s】项目加入通知";
    private static final String GNQ_PROJECT_WEEKLY_TITLE = "《更年期睡眠健康》项目数据周总结";
    private static final String GNQ_PROJECT_WEEKLY_CONTENT = "请查收上周的《更年期睡眠健康》项目数据周总结。您上周《更年期睡眠健康》项目中新增%s%s、%s%s、%s%s、%s%s。 <font color='#3F64FF'><a href='{\"K\":\"projectData\",\"V\":\"/doctor-app-h5/#/mindBody-project-data/%s?isCross=1\"}'>查看项目数据</a></font>";

    private static final String XSLG_PROGRESS_PROJECT_WEEKLY_TITLE = "《心身临观》项目周总结";
    private static final String XSLG_PROGRESS_PROJECT_WEEKLY_CONTENT = "请查收您上周的《心身临观》项目周总结。您上周在《心身临观》项目中新增%s名患者、%s例有效病历、%s份问卷。 <font color='#3F64FF'><a href='{\"K\":\"clinicalData\",\"V\":\"/doctor-app-h5/#/mindBody-progress-details/%s?isCross=1\"}'>查看临观完成进度</a></font>";
    private static final String GNQ_PROGRESS_PROJECT_WEEKLY_TITLE = "《更年期睡眠健康》临观数据周总结";
    private static final String GNQ_PROGRESS_PROJECT_WEEKLY_CONTENT = "请查收您上周的《更年期睡眠健康》临观数据周总结。您上周在《更年期睡眠健康》项目中新增%s名患者、%s份问卷。 <font color='#3F64FF'><a href='{\"K\":\"clinicalData\",\"V\":\"/doctor-app-h5/#/dataStatistics/%s?isCross=1\"}'>查看临观数据统计</a></font>";

    @Override
    public void sendProjectDoctorNotice(List<Long> ucDoctorIds, ActivityManageInfoResponse projectDetail) {
        if (CollUtil.isEmpty(ucDoctorIds) || Objects.isNull(projectDetail)) {
            return;
        }

        String title = String.format(MESSAGE_TITLE, projectDetail.getProjectName());
        String content = String.format(MESSAGE_CONTENT, projectDetail.getProjectName());

        List<Doctor> doctors = doctorService.getDoctorByUcIds(ucDoctorIds);
        List<Long> doctorIds = doctors.stream().map(Doctor::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(doctorIds)) {
            return;
        }
        log.info("发送医生通知栏消息,doctorIds:{},projectDetail:{}", JSONObject.toJSONString(doctorIds), JSONObject.toJSONString(projectDetail));
        MessageContentExtendDao contentExtendDao = new MessageContentExtendDao();
        contentExtendDao.setProjectId(projectDetail.getProjectId());
        contentExtendDao.setProjectCode(projectDetail.getProjectCode());
        contentExtendDao.setProjectName(projectDetail.getProjectName());
        contentExtendDao.setProjectType(projectDetail.getProjectType());

        List<MessagePushHistory> list = doctorIds.stream().map(i -> {
            MessagePushHistory messagePushHistory = new MessagePushHistory();
            messagePushHistory.setDoctorId(i);
            messagePushHistory.setContent(content);
            messagePushHistory.setType(NoticeSystemTypeEnum.ACCOUNT_INFORMATION.getCode());
            messagePushHistory.setCreatedAt(new Date());
            messagePushHistory.setIsRead(YesNoEnum.NO.getValue());
            messagePushHistory.setTitle(title);
            messagePushHistory.setContentExtend(JSONObject.toJSONString(contentExtendDao));
            return messagePushHistory;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendProjectCommonDataWeekly(DoctorWeeklyRequest request) {
        log.info("running sendProjectCommonDataWeekly task start | 指定 doctorIds:{}", request);
        //项目数据周报（更年期-管理员）
        //获取管理员
        List<MessagePushHistory> messages = getGNQProjectDetailData(projectDataWeeklyTitle, projectDataWeeklyContent);

        //临观数据周报（更年期-所有医生、心身临观-所有医生）
        List<MessagePushHistory> gnqMessages = getClinicalData(ActivityEnum.CLIMACTERIC.getCode(), gnqClinicalDataWeeklyTitle + getLastWeekRange(), gnqClinicalDataWeeklyContent);


        List<MessagePushHistory> xslgMessages = getClinicalData(ActivityEnum.MIND_BODY.getCode(), xslgClinicalDataWeeklyTitle + getLastWeekRange(), xslgClinicalDataWeeklyContent);

        messages.addAll(gnqMessages);
        messages.addAll(xslgMessages);
        if (Objects.nonNull(request) && CollUtil.isNotEmpty(request.getDoctorIds())) {
            messages = messages.stream()
                    .filter(item -> request.getDoctorIds().contains(item.getDoctorId()))
                    .collect(Collectors.toList());
        }

        this.saveBatch(messages);

        log.info("running sendProjectCommonDataWeekly task end");
    }


    private List<MessagePushHistory> getClinicalData(String projectCode, String title, String content) {
        ActivityProjectPatientDTO request = new ActivityProjectPatientDTO();
        request.setProjectCode(projectCode);
        ActivityProjectDoctorInfoVO doctorInfos = ucUserFacadePlus.projectDoctorInfos(request);
        ClinicalDataResponse clinicalData = assistantFeignPlus.getClinicalDataByDateType(projectCode, 4);
        //<doctorId,<category,categoryCnt>>
        Map<Long, Map<Integer, Integer>> doctorClinicalDataMap = Optional.ofNullable(clinicalData)
                .map(ClinicalDataResponse::getClinicalDataList)
                .orElse(new ArrayList<>())
                .stream()
                .collect(Collectors.groupingBy(ClinicalDataDTO::getDoctorId))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .stream()
                                .collect(Collectors.toMap(
                                        ClinicalDataDTO::getCategory,
                                        ClinicalDataDTO::getCategoryCnt,
                                        (e1, e2) -> e1
                                ))
                ));
        //每个医生内容不一致
        //非心身临观和更年期项目
        return Optional.ofNullable(doctorInfos)
                .map(ActivityProjectDoctorInfoVO::getAllDoctorIds)
                .orElse(new ArrayList<>())
                .stream()
                .map(d -> {
                    //每个医生内容不一致
                    String messageContent = getMessageContent(d, doctorClinicalDataMap, content, projectCode);
                    if (StrUtil.isBlank(messageContent)) {
                        //非心身临观和更年期项目
                        return null;
                    }
                    MessagePushHistory messagePushHistory = new MessagePushHistory();
                    messagePushHistory.setDoctorId(d);
                    messagePushHistory.setContent(messageContent);
                    messagePushHistory.setType(NoticeSystemTypeEnum.ACCOUNT_INFORMATION.getCode());
                    messagePushHistory.setCreatedAt(new Date());
                    messagePushHistory.setTitle(title);
                    return messagePushHistory;
                }).collect(Collectors.toList());
    }

    private String getMessageContent(Long doctorId, Map<Long, Map<Integer, Integer>> dataMap, String content, String projectCode) {
        if (ActivityEnum.CLIMACTERIC.getCode().equals(projectCode)) {
            Integer gnqPatientCnt = 0;
            Integer gnqQuestionCnt = 0;
            Map<Integer, Integer> map = dataMap.get(doctorId);
            if (MapUtil.isNotEmpty(map)) {
                gnqPatientCnt = map.getOrDefault(ClinicalDataStatisticsEnum.PARTICIPATE_PATIENT_CNT.getCode(), 0);
                gnqQuestionCnt = map.getOrDefault(ClinicalDataStatisticsEnum.QUESTIONNAIRE_COLLECTION_CNT.getCode(), 0);
            }
            return String.format(content, gnqPatientCnt, gnqQuestionCnt, projectCode);
        }
        if (ActivityEnum.MIND_BODY.getCode().equals(projectCode)) {
            Integer xslgPatientCnt = 0;
            Integer xslgEffectiveCnt = 0;
            Integer xslgQuestionCnt = 0;
            Map<Integer, Integer> map = dataMap.get(doctorId);
            if (MapUtil.isNotEmpty(map)) {
                xslgPatientCnt = map.getOrDefault(ClinicalDataStatisticsEnum.PARTICIPATE_PATIENT_CNT.getCode(), 0);
                xslgEffectiveCnt = map.getOrDefault(ClinicalDataStatisticsEnum.EFFECTIVE_MEDICAL_RECORD_CNT.getCode(), 0);
                xslgQuestionCnt = map.getOrDefault(ClinicalDataStatisticsEnum.QUESTIONNAIRE_COLLECTION_CNT.getCode(), 0);
            }
            return String.format(content, xslgPatientCnt, xslgEffectiveCnt, xslgQuestionCnt, projectCode);
        }
        return null;
    }

    private List<MessagePushHistory> getGNQProjectDetailData(String title, String content) {
        ActivityProjectPatientDTO dto = new ActivityProjectPatientDTO();
        ActivityEnum byCode = ActivityEnum.getByCode(ActivityEnum.CLIMACTERIC.getCode());
        dto.setProjectCode(ActivityEnum.CLIMACTERIC.getCode());
        dto.setProjectId(byCode.getId());
        ProjectManagerInfoVO projectManagerInfoVO = ucUserFacadePlus.projectManagerInfos(dto);
        List<Long> ucDoctorIds = Optional.ofNullable(projectManagerInfoVO).map(ProjectManagerInfoVO::getUcDoctorIds).orElse(Lists.newArrayList());
        //获取上周项目数据
        ProjectDataDetailResponse projectData = assistantFeignPlus.getProjectDataByDateType(ActivityEnum.CLIMACTERIC.getCode(), 4);
        Map<Integer, ProjectDataDetailDTO> detailMap = Optional.ofNullable(projectData)
                .map(ProjectDataDetailResponse::getProjectDataDetailDTOList)
                .orElse(Lists.newArrayList())
                .stream()
                .collect(Collectors.toMap(ProjectDataDetailDTO::getCategory, e -> e, (e1, e2) -> e1));
        List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorUcIdList(ucDoctorIds);
        List<Long> doctorIds = doctorVOList.stream().map(DoctorVO::getId).collect(Collectors.toList());
        return doctorIds.stream()
                .map(d -> {
                    MessagePushHistory messagePushHistory = new MessagePushHistory();
                    messagePushHistory.setDoctorId(d);
                    messagePushHistory.setContent(getProjectDataContent(detailMap, ActivityEnum.CLIMACTERIC.getCode(), content));
                    messagePushHistory.setType(NoticeSystemTypeEnum.ACCOUNT_INFORMATION.getCode());
                    messagePushHistory.setCreatedAt(new Date());
                    messagePushHistory.setIsRead(YesNoEnum.NO.getValue());
                    messagePushHistory.setTitle(title + getLastWeekRange());
                    return messagePushHistory;
                }).collect(Collectors.toList());
    }

    public String getLastWeekRange() {
        // 1. 获取当前日期
        DateTime today = DateUtil.date();

        // 2. 获取本周周一
        DateTime thisWeekMonday = DateUtil.beginOfWeek(today);

        // 3. 计算上周周一（本周周一减7天）
        DateTime lastWeekMonday = DateUtil.offsetDay(thisWeekMonday, -7);

        // 4. 计算上周周日（上周周一加6天）
        DateTime lastWeekSunday = DateUtil.offsetDay(lastWeekMonday, 6);

        DateTime[] dateTimes = {lastWeekMonday, lastWeekSunday};
        String start = DateUtil.format(dateTimes[0], "yy.MM.dd");
        String end = DateUtil.format(dateTimes[1], "yy.MM.dd");

        return "（" + start + "-" + end + "）";
    }

    public String getProjectDataContent(Map<Integer, ProjectDataDetailDTO> detailMap, String projectCode, String content) {
        List<Object> formatArgs = new ArrayList<>();
        for (ProjectDataDeatilEnum value : ProjectDataDeatilEnum.values()) {
            ProjectDataDetailDTO detailDTO = detailMap.get(value.getCode());
            if (ProjectDataDeatilEnum.PATIENT_CNT.getCode().equals(value.getCode())) {
                formatArgs.add(Optional.ofNullable(detailDTO).map(ProjectDataDetailDTO::getCategoryCnt).orElse(0));
                formatArgs.add(ProjectDataDeatilEnum.getDescByCode(value.getCode()));
            } else {
                formatArgs.add(Optional.ofNullable(detailDTO).map(ProjectDataDetailDTO::getCategoryCnt).orElse(0));
                formatArgs.add("个" + ProjectDataDeatilEnum.getDescByCode(value.getCode()));
            }
        }
        formatArgs.add(projectCode);
        return String.format(content, formatArgs.toArray());
    }
}
