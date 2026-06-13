package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.FollowupEngineConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.followup.FollowUpMedicationScheduleVO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.finance.model.enums.DoctorSunshineScanConditionEnum;
import com.drstrong.health.finance.model.request.SunshineScanEffectiveRequest;
import com.drstrong.health.followup.remote.domain.dto.FollowUpPlansDaDTO;
import com.drstrong.health.followupengine.remote.domain.dto.DoctorFollowupMedicationScheduleDTO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.mapper.PatientMedicationScheduleMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.FinanceFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.FullCourseServicesRemotePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IPatientMedicationScheduleService;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityRecordDetailInfoVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.ChineseHistoryPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;


@Service
@Slf4j
public class PatientMedicationScheduleServiceImpl extends ServiceImpl<PatientMedicationScheduleMapper, PatientMedicationSchedule> implements IPatientMedicationScheduleService {

    @Resource
    private PatientMedicationScheduleMapper patientMedicationScheduleMapper;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private FullCourseServicesRemotePlus fullCourseServicesRemotePlus;

    @Resource
    private ImServiceApi imServiceApi;

    @Value("${msg.invite-full-course.patient:平台邀请您加入全病程管理服务，将为您提供用药提醒、疗效追踪等贴心服务~}")
    private String inviteFullCourseToPatient;
    @Value("${msg.invite-full-course.doctor:正在邀请患者加入全病程管理服务。}")
    private String inviteFullCourseToDoctor;
    @Value("${msg.invite-full-course.bd:正在邀请患者加入全病程管理服务。}")
    private String inviteFullCourseToBD;
    @Value("${msg.invite-full-course.da:正在邀请患者加入全病程管理服务。}")
    private String inviteFullCourseToDA;
    @Value("${recommend.medication.schedule.last.day:3}")
    private Integer lastDay;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Override
    public boolean save(PatientMedicationSchedule entity) {
        boolean result = super.save(entity);

        Boolean flag = financeFeignPlus.judgeIsModelTwo(entity.getUcDoctorId());
        if (Boolean.TRUE.equals(flag)) {
            if (entity.getEffectiveFlag() == 0) {
                // 线上处方
                if (entity.getPrescriptionType() == 1 || entity.getPrescriptionType() == 2) {
                    scanEffective(entity.getUcDoctorId(), entity.getUcPatientId(), DoctorSunshineScanConditionEnum.ONLINE_MEDICAL_RECORDS.getValue());
                } else if (entity.getPrescriptionType() == 3) {
                    // 1. 标记为有效
                    scanEffective(entity.getUcDoctorId(), entity.getUcPatientId(), DoctorSunshineScanConditionEnum.OFFLINE_MEDICAL_RECORDS.getValue());

                    FullCourseRecordResponse fullCourseRecordResponse = patientFacadePlus.selectByUcDoctorIdAndUcPatientId(entity.getUcDoctorId(), entity.getUcPatientId());
                    if (null == fullCourseRecordResponse) {
                        // 1. 初始化全病程标记
                        patientFacadePlus.initCourseServices(entity.getUcDoctorId(), entity.getUcPatientId());
                        log.info("患者发送全病程消息 param:{}", entity);
                        // 2. 发消息
                        // 2024-07-25 全病程1.4 去除
//                        sendSystemMsg(entity.getUcDoctorId(), entity.getUcPatientId());
                        // 3. 生成工单
                        fullCourseServicesRemotePlus.pushFullCourseServicesFlag(entity.getUcDoctorId(), entity.getUcPatientId());
                    }
                }
            }
        }
        return result;
    }

    private void sendSystemMsg(Long ucDoctorId, Long ucPatientId) {
        try {
            Thread.sleep(900);
            String groupId;
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            if (response.isSuccess() && response.getData() != null) {
                groupId = response.getData().getGroupId();
            } else {
                log.info("未查询到私聊群信息：ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
                return;
            }
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("toPatient", inviteFullCourseToPatient);
            map.put("toDoctor", inviteFullCourseToDoctor);
            map.put("toBd", inviteFullCourseToBD);
            map.put("toDa", inviteFullCourseToDA);
            log.info("生成有效用药计划，发送系统消息，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.INVITE_PATIENT_JOIN_FULL_COURSE_SERVICES.getBusinessType()), map);
            log.info("生成有效用药计划，发送系统消息，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常", e);
        }
    }



    public void scanEffective(Long ucDoctorId, Long ucPatientId, Integer flag) {
        SunshineScanEffectiveRequest sunshineScanEffectiveRequest = new SunshineScanEffectiveRequest();
        sunshineScanEffectiveRequest.setUcDoctorId(ucDoctorId);
        sunshineScanEffectiveRequest.setUcPatientId(ucPatientId);
        sunshineScanEffectiveRequest.setDoctorSunshineScanCondition(flag);
        financeFeignPlus.scanEffective(sunshineScanEffectiveRequest);
    }



    @Override
    public List<OrderDeliveryDTO> selectOrderDeliveryDTOList(Date dateFrom, Date dateTo) {
        LambdaQueryWrapper<PatientMedicationSchedule> select = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getDeleteFlag, DelFlagEnum.NO.getValue())
                .between(PatientMedicationSchedule::getBeginTime,dateFrom,dateTo)
                .eq(PatientMedicationSchedule::getEffectiveFlag,MedicationPlanConstant.EFFECTIVE)
                .in(PatientMedicationSchedule::getPrescriptionType,Arrays.asList(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(),PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode()))
                ;
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(select);
        if (CollectionUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        List<OrderDeliveryDTO> orderDeliveryDTOS = new ArrayList<>();
        list.forEach(i->{
            OrderDeliveryDTO orderDeliveryDTO = new OrderDeliveryDTO();
            orderDeliveryDTO.setPatientId(i.getPatientId());
            orderDeliveryDTO.setUcPatientId(i.getUcPatientId());
            orderDeliveryDTO.setDoctorId(i.getDoctorId());
            orderDeliveryDTO.setUcDoctorId(i.getUcDoctorId());
            orderDeliveryDTO.setSerialNumber(i.getSerialNumber());
            orderDeliveryDTO.setRecomId(i.getPrescriptionId());
            orderDeliveryDTO.setReceiverTime(i.getBeginTime());
            orderDeliveryDTOS.add(orderDeliveryDTO);
        });
        return orderDeliveryDTOS;
    }

    @Override
    @Transactional
    public Boolean handleDoctorFollowupMedicationSchedule(DoctorFollowupMedicationScheduleDTO dto) {
        switch (dto.getHandleDoctorFollowupType()) {
            case FollowupEngineConstant.HANDLE_DR_FU_TYPE_ADD:
                // 添加时候直接添加即可
                insertDoctorFollowupSchedule(dto);
                break;
            case FollowupEngineConstant.HANDLE_DR_FU_TYPE_UPDATE:
                // 更新时 无效上一条 再新增一条
                invalidDoctorFollowupSchedule(dto);
                insertDoctorFollowupSchedule(dto);
                break;
            case FollowupEngineConstant.HANDLE_DR_FU_TYPE_CANCEL:
                // 取消时  直接置为无效
                invalidDoctorFollowupSchedule(dto);
                break;
            default:
                log.info("未匹配到对应的处理类型:{}",dto.getHandleDoctorFollowupType());
                break;
        }

        return true;
    }

    @Override
    public List<PatientMedicationSchedule> getFollowUpRemindSchedule() {
        List<PatientMedicationSchedule> followUpRemindScheduleList = patientMedicationScheduleMapper.getFollowUpRemindSchedule();
        return followUpRemindScheduleList;
    }

    @Override
    public List<PatientMedicationSchedule> getFutureNotJudgeSchedule() {
        List<PatientMedicationSchedule> futureNotJudgeScheduleList = patientMedicationScheduleMapper.getFutureNotJudgeSchedule(lastDay);
        return futureNotJudgeScheduleList;
    }

    @Override
    public PageResult<FollowUpMedicationScheduleVO> pagingPatientMedicationSchedule(FollowUpPlansDaDTO dto) {

        Page<PatientMedicationSchedule> pageQuery = new Page<>(dto.getPageNo(), dto.getPageSize());
        LambdaQueryWrapper<PatientMedicationSchedule> query = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getUcPatientId, dto.getUcPatientId())
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL)
                .eq(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.EFFECTIVE)
                .eq(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.NOT_EXPIRED)
                .in(!CollectionUtil.isEmpty(dto.getPrescriptionType()),PatientMedicationSchedule::getPrescriptionType, dto.getPrescriptionType())
                .ge(dto.getLimitTime()!=null,PatientMedicationSchedule::getCreatedAt,dto.getLimitTime())
                .orderByDesc(PatientMedicationSchedule::getCreatedAt);

        IPage<PatientMedicationSchedule> scheduleIPage = this.page(pageQuery, query);
        if (Objects.isNull(scheduleIPage) || CollUtil.isEmpty(scheduleIPage.getRecords())) {
            return new PageResult<>();
        }
        return new PageResult<>(BeanUtil.copyToList(scheduleIPage.getRecords(), FollowUpMedicationScheduleVO.class), (int) scheduleIPage.getTotal(), dto.getPageSize(), dto.getPageNo());
    }

    @Override
    public FollowUpMedicationScheduleVO getPatientMedicationScheduleById(Long medicationScheduleId) {
        log.info("查询用药计划medicationScheduleId：{}",medicationScheduleId);
        PatientMedicationSchedule patientMedicationSchedule = this.getById(medicationScheduleId);
        if (Objects.isNull(patientMedicationSchedule)){
            return null;
        }

        FollowUpMedicationScheduleVO vo = new FollowUpMedicationScheduleVO();
        BeanUtils.copyProperties(patientMedicationSchedule, vo);
        log.info("获取用药计划详情detail：{}",vo);
        return vo;
    }

    @Override
    public FollowUpMedicationScheduleVO getPatientMedicationScheduleByRecomIdAndRecomType(Long recomId, Integer recomType) {
        log.info("根据处方id、处方类型获取用药计划入参：{} recomType:{}",recomId,recomType);
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionId, recomId)
                .eq(PatientMedicationSchedule::getPrescriptionType, recomType)
                .orderByDesc(PatientMedicationSchedule::getId);
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        if (list.size() > 1) {
            log.error("根据处方id、处方类型获取用药计划查询出多条数据，请及时处理：{}", list);
        }
        PatientMedicationSchedule schedule = list.get(0);
        FollowUpMedicationScheduleVO vo = new FollowUpMedicationScheduleVO();
        BeanUtils.copyProperties(schedule, vo);
        log.info("根据处方id、处方类型获取用药计划返回：{}",vo);
        return vo;
    }

    @Override
    public Date queryMedicationEndTimeByMedicationScheduleId(Long medicationScheduleId) {
        PatientMedicationSchedule patientMedicationSchedule = this.getBaseMapper().selectById(medicationScheduleId);
        if (Objects.isNull(patientMedicationSchedule)) {
            return null;
        }
        return DateTimeUtil.getEndOfDay(patientMedicationSchedule.getEndTime());
    }

    @Override
    public PatientMedicationSchedule getBySerialNumber(String serialNumber) {
        return this.getOne(Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getSerialNumber, serialNumber)
                .orderByDesc(PatientMedicationSchedule::getId)
                .last("limit 1"));
    }

    @Override
    public List<PatientMedicationSchedule> getBySerialNumbers(Set<String> serialNumbers) {
        List<PatientMedicationSchedule> schedules = new ArrayList<>();
        if (CollectionUtil.isEmpty(serialNumbers)) {
            return schedules;
        }
        schedules = this.list(Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .in(PatientMedicationSchedule::getSerialNumber, serialNumbers).orderByDesc(PatientMedicationSchedule::getId));
        // 去除serialNumber重复的数字，取最新的  一般不会出现，假如出现脏数据, 至少不会报错
        Set<String> duplicateRemovalSet = new HashSet<>();
        // 重复时  移除该元素
        schedules.removeIf(schedule -> !duplicateRemovalSet.add(schedule.getSerialNumber()));
        return schedules;
    }

    @Override
    public List<PatientMedicationSchedule> getByPrescriptionId(Collection<Long> recommendIds) {
        List<PatientMedicationSchedule> schedules = new ArrayList<>();
        if (CollectionUtil.isEmpty(recommendIds)) {
            return schedules;
        }
        schedules = this.list(Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .in(PatientMedicationSchedule::getPrescriptionId, recommendIds).orderByDesc(PatientMedicationSchedule::getId));
        // 去除prescriptionId重复的数字，取最新的  一般不会出现，假如出现脏数据, 至少不会报错
        Set<Long> duplicateRemovalSet = new HashSet<>();
        // 重复时  移除该元素
        schedules.removeIf(schedule -> !duplicateRemovalSet.add(schedule.getPrescriptionId()));
        return schedules;
    }

    @Override
    public List<PatientMedicationSchedule> listByRecomCreatTime(Date recomCreatedAt, Long ucDoctorId, Long ucPatientId) {
        return this.list(Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .between(PatientMedicationSchedule::getRecomCreatedAt, DateUtil.beginOfDay(recomCreatedAt), DateUtil.endOfDay(recomCreatedAt))
                .eq(PatientMedicationSchedule::getUcPatientId, ucPatientId)
                .eq(PatientMedicationSchedule::getUcDoctorId, ucDoctorId));
    }

    private void invalidDoctorFollowupSchedule(DoctorFollowupMedicationScheduleDTO dto) {
        patientMedicationScheduleMapper.update(null, Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getBusinessId, dto.getFuFollowupPlanId().toString())
                .eq(PatientMedicationSchedule::getPrescriptionType, PrescriptionConstant.PRES_NONE_DOCTOR_FOLLOW_UP)
                //.eq(PatientMedicationSchedule::getUcDoctorId, dto.getUcDoctorId())
                // .eq(PatientMedicationSchedule::getUcPatientId, dto.getUcPatientId())
                .eq(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.EFFECTIVE)
                .set(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.INVALID));
        log.info("无效用药计划成功：dto={}", dto);
    }

    private void insertDoctorFollowupSchedule(DoctorFollowupMedicationScheduleDTO dto) {
        PatientMedicationSchedule schedule = new PatientMedicationSchedule();
        schedule.setPrescriptionType(PrescriptionConstant.PRES_NONE_DOCTOR_FOLLOW_UP);
        schedule.setBusinessId(dto.getFuFollowupPlanId().toString());
        schedule.setUcPatientId(dto.getUcPatientId());
        schedule.setPatientId(dto.getPatientId());
        schedule.setDoctorId(dto.getDoctorId());
        schedule.setUcDoctorId(dto.getUcDoctorId());
        schedule.setEffectiveFlag(MedicationPlanConstant.EFFECTIVE);
        schedule.setExpiredFlag(MedicationPlanConstant.NOT_EXPIRED);
        schedule.setPlanEndDate(dto.getRemindTime());
        save(schedule);
        log.info("保存用药计划成功：schedule={}", schedule);
    }


}
