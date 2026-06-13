package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.dto.CaseShareMsg;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PatientCaseInfoMessage;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.common.response.doctor.PatientCaseInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.PatientCaseInfo;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.PatientCaseInfoMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorAssistantFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.ImGroupApiPlus;
import com.naiterui.ehp.bs.doctor.remote.pro.PatientFacadePlus;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.vo.DealShareCaseVo;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:54
 */
@Service
@Slf4j
public class PatientCaseInfoServiceImpl extends ServiceImpl<PatientCaseInfoMapper, PatientCaseInfo> implements PatientCaseInfoService {

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private IDrTeamService drTeamService;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private ImGroupApiPlus imGroupApiPlus;

    @Resource
    private IDrTeamMemberService drTeamMemberService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IHospitalService hospitalService;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private DoctorAssistantFacadePlus doctorAssistantFacadePlus;

    @Value("${bs.doctor.rocketmq.patient.case.info.update.read.topic:topId_patient_case_info_update_read}")
    private String patientCaseInfoUpdateReadTopic;

    @Value("${patient.case.info.read.delay.time.min.second:120}")
    private Integer readDelayTimeMinSecond;

    @Value("${patient.case.info.read.delay.time.max.second:1200}")
    private Integer readDelayTimeMaxSecond;

    @Value("${patient.case.info.send.case.to.team.leader:已发送病例给%s医生查看，请耐心等待}")
    private String sendCaseToTeamLeaderMsg;

    @Value("#{'${patient.case.info.send.team.leader.read.case.msg}'.split(',')}")
    private List<String> teamLeaderReadCaseMsg;

    @Value("${patient.case.info.send.team.leader.auto.mark.read:false}")
    private boolean autoMarkAsRead;

    @Value("${backlog.expire.days:1}")
    public int backlogExpireDays;

    @Value("${backlog.expire.second:86400}")
    private Integer backlogExpireSecond;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void shareCase(PatientCaseInfoRequest request) {
        if (CollUtil.isNotEmpty(request.getImMsgId())&& request.getImMsgId().size() > 100) {
            throw new BusinessException(ExceptionCodes.FAILED, "所选聊天记录已超过最大上限100条！");
        }
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(request.getUcPatientId());
        if (patientVO == null) {
            throw new BusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        Doctor doctor = doctorService.getDoctorByUcId(request.getUcDoctorId());
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        DrTeam doctorTeam = drTeamService.getById(request.getDoctorTeamId());
        if (doctorTeam == null) {
            throw new BusinessException(ExceptionCodes.FAILED, "医生团队不存在！");
        }
        // 校验团队成员
        DrTeamMember teamMember = getTeamMemberById(request);
        if (!request.getUcDoctorId().equals(doctorTeam.getUcTeamLeaderId()) && Objects.isNull(teamMember)) {
            throw new BusinessException(ExceptionCodes.FAILED, "您不在团队中，无法分享！");
        }

        // 构建参数
        PatientCaseInfo po = buildPatientCaseInfo(request, patientVO, doctorTeam);
        baseMapper.insert(po);
        Doctor teamDoctor = doctorService.getDoctorByUcId(request.getTeamMemberUcId());
        generateDoctorShareCasesBacklog(teamDoctor.getId(), teamDoctor.getUcUserId(), doctorTeam.getTeamLeaderName(), doctor.getName(), StrUtil.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName(), po.getId());

        // 发送系统消息到患者群
        sendCaseToTeamLeader(request.getUcPatientId(), request.getUcDoctorId(), MsgTypeEnum.SEND_CASE_TO_TEAM_LEADER.getBusinessType(),
                String.format(sendCaseToTeamLeaderMsg, teamDoctor.getName()));
        // 是否延迟自动已读
        if (autoMarkAsRead) {
            // 发送已读的延时mq
            CommonMqMsg mqMsg = CommonMqMsg.builder().businessId(po.getId()).build();
            // 随机一个时间
            int randomNumber = new Random().nextInt(readDelayTimeMaxSecond - readDelayTimeMinSecond) + readDelayTimeMinSecond;
            mqMessageHandler.sendSelfDefineDelayMsg(patientCaseInfoUpdateReadTopic, null, randomNumber, mqMsg);
        }
    }

    @Override
    public PatientCaseInfoVO detailById(Long id) {
        PatientCaseInfo patientCaseInfo = baseMapper.selectById(id);
        if (Objects.isNull(patientCaseInfo)) {
            throw new BusinessException(ExceptionCodes.FAILED, "未查询到分享病例！");
        }

        // 构建返回实体类
        PatientCaseInfoVO vo = buildPatientCaseInfoVO(patientCaseInfo);

        String groupId = imGroupApiPlus.getGroupIdByOwnerAndPatientId(patientCaseInfo.getUcDoctorId(), patientCaseInfo.getUcPatientId());
        vo.setGroupId(groupId);

        // 查询聊天记录
        if (StringUtils.isNotBlank(patientCaseInfo.getImMsgId())) {
            List<Long> imMsgIds = Arrays.stream(patientCaseInfo.getImMsgId().split(",")).map(Long::parseLong).collect(Collectors.toList());
            List<ImMsgRecordVO> chatRecordsByMsgIds = imGroupApiPlus.getChatRecordsByMsgIds(imMsgIds);
            vo.setImMsgId(chatRecordsByMsgIds);
        }
        return vo;
    }

    @Override
    public void updateReadStatus(Long id, Long reviewerUcUserId) {
        PatientCaseInfo patientCaseInfo = baseMapper.selectById(id);
        if (Objects.isNull(patientCaseInfo) || YesNoEnum.YES.getValue().equals(patientCaseInfo.getReadStatus())) {
            return;
        }
        DrTeam doctorTeam = drTeamService.getById(patientCaseInfo.getDoctorTeamId());
        if (doctorTeam == null) {
            return;
        }

        // 发送系统消息到患者群 提示消息已读
        sendTeamLeaderReadMsg(patientCaseInfo.getUcPatientId(), patientCaseInfo.getUcDoctorId(), patientCaseInfo);
        // 关闭代办
        closeBacklogForDoctorShareCases(id);
        PatientCaseInfo caseInfo = new PatientCaseInfo();
        caseInfo.setId(patientCaseInfo.getId());
        caseInfo.setReadStatus(YesNoEnum.YES.getValue());
        // 设置审核人和审核时间
        if (Objects.nonNull(reviewerUcUserId)) {
            caseInfo.setReviewerUcUserId(reviewerUcUserId);
        }
        caseInfo.setReviewTime(new Date());
        baseMapper.updateById(caseInfo);
    }
    @Override
    public void whetherShareCase(PatientCaseInfoRequest request) {
        log.info("判断是否分享过病例，传参 param:{}", request);
        DrTeam doctorTeam = drTeamService.getById(request.getDoctorTeamId());
        if (doctorTeam == null) {
            return;
        }
        // 校验团队成员
        DrTeamMember teamMember = getTeamMemberById(request);
        if (!request.getUcDoctorId().equals(doctorTeam.getUcTeamLeaderId()) && Objects.isNull(teamMember)) {
            log.info("医生不在团队中，无需分享！");
            return;
        }
        PatientCaseInfo patientCaseInfo = baseMapper.selectBySessionId(request.getSessionId());
        //如果没分享过病例
        if (Objects.isNull(patientCaseInfo)) {
            PatientVO patientVO = patientFacadePlus.selectByUcUserId(request.getUcPatientId());
            if (patientVO == null) {
                return;
            }
            // 自动生成数据默认团长
            request.setTeamMemberUcId(doctorTeam.getUcTeamLeaderId());
            request.setTeamMemberRole(DoctorTeamRoleEnum.LEADER.getCode());
            PatientCaseInfo po = buildPatientCaseInfo(request, patientVO, doctorTeam);
            baseMapper.insert(po);
        }
    }

    @Override
    public void updateGuidanceAdvice(PatientCaseInfoRequest request) {
        if (Objects.isNull(request.getId())) {
            return;
        }
        PatientCaseInfo patientCaseInfo = this.getById(request.getId());
        if (Objects.isNull(patientCaseInfo)) {
            log.error("未查询到分享病例，id={}", request.getId());
            return;
        }

        if (StringUtils.isNotBlank(request.getGuidanceAdvice())){
            PatientCaseInfo info = new PatientCaseInfo();
            info.setId(patientCaseInfo.getId());
            info.setGuidanceAdvice(request.getGuidanceAdvice());
            updateById(info);
        }
        this.updateReadStatus(patientCaseInfo.getId(), UserUtil.getUserId());
    }

    @Override
    public void dealShareCase(DealShareCaseVo request) {
        PatientCaseInfoRequest patientCaseInfo = BeanUtil.toBean(request, PatientCaseInfoRequest.class);
        patientCaseInfo.setId(request.getBusinessId());
        updateGuidanceAdvice(patientCaseInfo);

        doctorAssistantFacadePlus.closeBacklog(request.getBacklogId());

    }

    private void sendTeamLeaderReadMsg(Long ucPatientId, Long ucDoctorId, PatientCaseInfo patientCaseInfo) {
        String groupId = imGroupApiPlus.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        if (StringUtils.isBlank(groupId)) {
            return;
        }
        Doctor doctor = doctorService.getDoctorByUcId(patientCaseInfo.getTeamMemberUcId());
        // 从集合中，随机取一个字符串
        String randomString = teamLeaderReadCaseMsg.get(new Random().nextInt(teamLeaderReadCaseMsg.size()));

        //发送系统消息
        CaseShareMsg caseShareMsg=new CaseShareMsg();

        caseShareMsg.setCaseInfoId(patientCaseInfo.getId());
        if (StringUtils.isNotBlank(patientCaseInfo.getGuidanceAdvice())) {
            caseShareMsg.setMsgTxt(String.format("%s医生已查阅病例并出具了指导意见，点击查看", doctor.getName()));
        }else{
            caseShareMsg.setMsgTxt(String.format("%s医生已查阅病例，点击查看", doctor.getName()));
        }
        caseShareMsg.setHighLightMsg("点击查看");
        caseShareMsg.setPrescriptionSn(patientCaseInfo.getRecomIds());
        caseShareMsg.setMsgContent(randomString);
        caseShareMsg.setTeamLeaderName(doctor.getName());
        caseShareMsg.setTeamLeaderHeadUrl(ImageUrlUtil.genFilePath(doctor.getHeadUrl()));
        Map map = JSON.parseObject(JSON.toJSONString(caseShareMsg), Map.class);

        imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.TEAM_LEADER_READ_CASE.getBusinessType()), map);
    }

    private void sendCaseToTeamLeader(Long ucPatientId, Long ucDoctorId, Integer msgType, String msg) {
        String groupId = imGroupApiPlus.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        if (StringUtils.isBlank(groupId)) {
            return;
        }
        //发送系统消息
        Map<String, Object> map = new HashMap<>();
        map.put("toPatient", msg);
        map.put("toDoctor", msg);
        map.put("toBd", msg);
        map.put("toDa", msg);
        imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(msgType), map);
    }

    private PatientCaseInfo buildPatientCaseInfo(PatientCaseInfoRequest request, PatientVO patientVO, DrTeam doctorTeam) {
        PatientCaseInfo po = new PatientCaseInfo();
        po.setDoctorId(request.getDoctorId());
        po.setUcDoctorId(request.getUcDoctorId());
        po.setUcPatientId(request.getUcPatientId());
        po.setDoctorTeamId(request.getDoctorTeamId());
        po.setPatientAge(patientVO.getAge());
        po.setSummary(request.getSummary());
        po.setTeamMemberUcId(request.getTeamMemberUcId());
        po.setTeamMemberRole(request.getTeamMemberRole());
        if (CollUtil.isNotEmpty(request.getImMsgId())) {
            String msgIds = request.getImMsgId().stream().map(String::valueOf).collect(Collectors.joining(","));
            po.setImMsgId(msgIds);
        }
        if (CollUtil.isNotEmpty(request.getRecomIds())) {
            String recomIds = String.join(",", request.getRecomIds());
            po.setRecomIds(recomIds);
        }
        po.setCreatedBy(request.getUcDoctorId());
        po.setChangedBy(request.getUcDoctorId());
        if (Objects.nonNull(request.getUcDoctorId()) && Objects.nonNull(request.getUcPatientId()) && Objects.isNull(request.getSessionId())) {
            CureConsultPatientDateVO onlyConsultRecently = cureFeignPlus.getOnlyConsultRecently(request.getUcPatientId(), request.getUcDoctorId());
            po.setConsultId(Long.valueOf(onlyConsultRecently.getId()));
        } else if (Objects.nonNull(request.getSessionId())) {
            // 如果是通过sessionId插入的，说明是支付回调自动插入分享数据，默认已读
            po.setConsultId(request.getSessionId());
            po.setReadStatus(YesNoEnum.YES.getValue());
            po.setReviewTime(new Date()); // 自动插入的，默认审核时间
            po.setCreatedBy(null);  // 区分自动插入和手动插入
            po.setChangedBy(null);
        }
        return po;
    }

    private PatientCaseInfoVO buildPatientCaseInfoVO(PatientCaseInfo patientCaseInfo) {
        PatientCaseInfoVO vo = new PatientCaseInfoVO();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(patientCaseInfo.getUcPatientId());
        Doctor doctor = doctorService.getDoctorByUcId(patientCaseInfo.getUcDoctorId());
        if (Objects.nonNull(doctor) && Objects.nonNull(doctor.getHospitalId())) {
            HospitalVO hospitalVo = hospitalService.getHospitalById(doctor.getHospitalId());
            vo.setHospitalName(Objects.nonNull(hospitalVo) ? hospitalVo.getName() : "");
        }
        vo.setTeamMemberRole(patientCaseInfo.getTeamMemberRole());
        Doctor teamMemberUcId = doctorService.getDoctorByUcId(patientCaseInfo.getTeamMemberUcId());
        if (Objects.nonNull(teamMemberUcId)) {
            vo.setTeamMemberName(teamMemberUcId.getName());
            vo.setTeamMemberHeadUrl(ImageUrlUtil.genFilePath(teamMemberUcId.getHeadUrl()));
        }
        vo.setId(patientCaseInfo.getId());
        vo.setDoctorId(patientCaseInfo.getDoctorId());
        vo.setUcDoctorId(patientCaseInfo.getUcDoctorId());
        vo.setDoctorName(doctor.getName());
        vo.setDoctorHeadUrl(ImageUrlUtil.genFilePath(doctor.getHeadUrl()));
        vo.setReadStatus(patientCaseInfo.getReadStatus());
        vo.setDoctorTeamId(patientCaseInfo.getDoctorTeamId());
        vo.setPatientHeadUrl(patientVO.getHeadUrl());
        vo.setUcPatientId(patientCaseInfo.getUcPatientId());
        vo.setPatientName(StringUtils.isBlank(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
        vo.setPatientGender(patientVO.getGender());
        vo.setPatientAge(patientCaseInfo.getPatientAge());
        vo.setSummary(patientCaseInfo.getSummary());
        vo.setGuidanceAdvice(patientCaseInfo.getGuidanceAdvice());
        if (StringUtils.isNotBlank(patientCaseInfo.getRecomIds())) {
            vo.setRecomIds(Arrays.asList(patientCaseInfo.getRecomIds().split(",")));
        }
        return vo;
    }

    private DrTeamMember getTeamMemberById(PatientCaseInfoRequest request) {
        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper = Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, request.getDoctorTeamId())
                .eq(DrTeamMember::getDoctorId, request.getDoctorId())
                .eq(DrTeamMember::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeamMember::getExitFlag, YesNoEnum.NO.getValue())
                .eq(DrTeamMember::getIsDeleted, YesNoEnum.NO.getValue())
                .last(" limit 1");
        return drTeamMemberService.getOne(memberQueryWrapper);
    }

    private void generateDoctorShareCasesBacklog(Long doctorId, Long doctorUcUserId, String teamLeaderName, String doctorName, String patientName, Long patientCaseInfoId) {
        BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(doctorUcUserId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.DOCTOR_SHARE_CASES.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_SHARE_CASES.getValue())
                .setBusinessId(patientCaseInfoId)
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_DOCTOR_SHARE_CASES)
                .setBacklogContent(String.format(BacklogConstant.BACKLOG_CONTENT_DOCTOR_SHARE_CASES, teamLeaderName, doctorName, patientName))
                .setBacklogOperation(BacklogOperationEnum.DOCTOR_SHARE_CASES_GENERATE.getValue())
                .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                .setExpiredTime(DateUtils.addDays(new Date(), backlogExpireDays))
                .setRemindTime(DateUtils.addDays(new Date(), backlogExpireDays))
                .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                .setCreatedBy(doctorUcUserId)
                .setChangedBy(doctorUcUserId);
        try {
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);

            // 24小时自动完成
            CommonMqMsg mqMsg = CommonMqMsg.builder().businessId(patientCaseInfoId).build();
            mqMessageHandler.sendSelfDefineDelayMsg(patientCaseInfoUpdateReadTopic, null, backlogExpireSecond, mqMsg);
        } catch (Exception e) {
            log.error("生成医生分享案例待办异常，businessId={}", doctorUcUserId, e);
        }
    }


    private void closeBacklogForDoctorShareCases(Long patientCaseInfoId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_SHARE_CASES.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_SHARE_CASES_CLOSE.getValue())
                    .setBusinessId(patientCaseInfoId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
            log.info("关闭医生分享案例待办 patientCaseInfoId:{}", patientCaseInfoId);
        } catch (Exception e) {
            log.error("关闭医生分享案例待办异常，patientCaseInfoId={}", patientCaseInfoId, e);
        }
    }

    public void expireBacklogForDoctorShareCases(Long patientCaseInfoId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_SHARE_CASES.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_SHARE_CASES_INVALID.getValue())
                    .setBusinessId(patientCaseInfoId);
            mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogExpireSecond, bankCardBacklogMqMsg);
            log.info("失效医生分享案例待办 patientCaseInfoId:{}", patientCaseInfoId);
        } catch (Exception e) {
            log.error("失效医生分享案例待办异常，patientCaseInfoId={}", patientCaseInfoId, e);
        }
    }
}
