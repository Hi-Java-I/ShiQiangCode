package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.remote.api.schedule.ScheduleServiceApi;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.mapper.PatientMedicationScheduleMapper;
import com.naiterui.ehp.bs.recommend.service.IActivityPresRelationService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IHistoryDataDealService;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author liping
 * @since 2023/7/4
 * 全病程5.1处理历史数据使用，后续迭代可删除此类
 */
@Slf4j
@Service
public class HistoryDataDealServiceImpl implements IHistoryDataDealService {

    @Autowired
    private IMedicationRecomDao medicationRecomDao;

    @Autowired
    private PatientMedicationScheduleMapper patientMedicationScheduleMapper;

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    @Autowired
    private IActivityPresRelationService activityPresRelationService;
    @Resource
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacade doctorFacade;
    @Resource
    private ScheduleServiceApi scheduleServiceApi;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signForGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        MedicationRecom recom = medicationRecomDao.getMedicationRecomById(medicationPlanMqMsg.getRecomId());
        if (null == recom) {
            log.error("根据参数未查询到处方相关信息：{}", medicationPlanMqMsg);
            return;
        }
//        if (activityPresRelationService.checkPreIsActivity(recom.getId(), PrescriptionConstant.PRES_ONLINE)) {
//            log.error("临观处方不生成用药计划：{}", medicationPlanMqMsg);
//            return;
//        }
        // 幂等性处理
        if (checkIsDealMedicationPlan(recom.getId(), recom.getRecomType())) {
            log.error("当前处方已处理用药计划：{}", medicationPlanMqMsg);
            return;
        }
        // 查询有效未过期的用药计划
        PatientMedicationSchedule goingSchedule = getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(recom.getDoctorId(), recom.getPatientId());
        PatientMedicationSchedule schedule = buildPatientMedicationScheduleByInlineRecom(recom, medicationPlanMqMsg);
        // 没有有效未过期的数据则直接插入有效未过期的用药计划
        if (null == goingSchedule) {
            schedule.setEffectiveFlag(MedicationPlanConstant.EFFECTIVE);
            schedule.setExpiredFlag(MedicationPlanConstant.NOT_EXPIRED);
            patientMedicationScheduleMapper.insert(schedule);
            return;
        }

        // 原用药计划处方创建时间与当前记录的处方创建时间在同一天则插入无效已过期记录
        if (DateTimeUtil.isSameDay(recom.getCreatedAt(), goingSchedule.getRecomCreatedAt())) {
            schedule.setEffectiveFlag(MedicationPlanConstant.INVALID);
            schedule.setExpiredFlag(MedicationPlanConstant.EXPIRED);
            patientMedicationScheduleMapper.insert(schedule);
            return;
        }

        // 原用药计划结束时间晚于新用药计划则插入无效已过期记录
        if (goingSchedule.getEndTime().getTime() >= schedule.getEndTime().getTime()) {
            schedule.setEffectiveFlag(MedicationPlanConstant.INVALID);
            schedule.setExpiredFlag(MedicationPlanConstant.EXPIRED);
            patientMedicationScheduleMapper.insert(schedule);
            return;
        }

        // 新用药计划结束时间晚于原用药计划
        // 原用药计划改为过期，并插入有效未过期记录
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, goingSchedule.getId())
                .set(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.EXPIRED);
        patientMedicationScheduleMapper.update(null, updateWrapper);

        schedule.setEffectiveFlag(MedicationPlanConstant.EFFECTIVE);
        schedule.setExpiredFlag(MedicationPlanConstant.NOT_EXPIRED);
        patientMedicationScheduleMapper.insert(schedule);
    }

    private boolean checkIsDealMedicationPlan(Long recomId, Integer recomType) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionId, recomId)
                .eq(PatientMedicationSchedule::getPrescriptionType, recomType)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL);
        return patientMedicationScheduleMapper.selectCount(wrapper) > 0;
    }

    /**
     * 构建线上处方用药计划实体类
     * @param medicationRecom
     * @param medicationPlanMqMsg
     * @return
     */
    private PatientMedicationSchedule buildPatientMedicationScheduleByInlineRecom(MedicationRecom medicationRecom, MedicationPlanMqMsg medicationPlanMqMsg) {
        PatientMedicationSchedule entity = new PatientMedicationSchedule();
        entity.setPrescriptionId(medicationRecom.getId());
        entity.setSerialNumber(medicationRecom.getSerialNumber());
        entity.setPrescriptionType(medicationRecom.getRecomType());
        entity.setPatientId(medicationRecom.getPatientId());
        entity.setUcPatientId(medicationRecom.getUcPatientId());
        entity.setDoctorId(medicationRecom.getDoctorId());
        entity.setUcDoctorId(medicationRecom.getUcDoctorId());
        entity.setRecomCreatedAt(medicationRecom.getCreatedAt());
        entity.setBeginTime(medicationPlanMqMsg.getSignOrUploadDate());
        // 获取用药周期
        PresActivityInfoBO presInfo = drMedicationRecomService.getOnlinePresInfo(medicationRecom.getId());
        entity.setMedicationCycle(presInfo.getMedicationCycle());
        entity.setEndTime(DateUtil.addDays(entity.getBeginTime(), presInfo.getMedicationCycle()));
        if (presInfo.getMedicationCycle() >= 7) {
            entity.setPlanEndDate(DateUtil.addDays(entity.getEndTime(), -3));
        } else {
            entity.setPlanEndDate(entity.getEndTime());
        }
        return entity;
    }

    /**
     * 根据医生和患者id获取有效未过期的用药计划
     * @param doctorId
     * @param patientId
     * @return
     */
    private PatientMedicationSchedule getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getDoctorId, doctorId)
                .eq(PatientMedicationSchedule::getPatientId, patientId)
                .eq(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.EFFECTIVE)
                .eq(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.NOT_EXPIRED)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL)
                .orderByDesc(PatientMedicationSchedule::getId);
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return null;
        } else {
            if (list.size() > 1) {
                log.error("根据医生和患者id获取有效未过期的用药计划查询出多条数据，请及时处理：{}", list);
            }
            return list.get(0);
        }
    }

    public void addReminderScheduleTheme(PatientMedicationSchedule schedule) {
        log.info("addReminderScheduleTheme receive PatientMedicationSchedule={}", schedule);
        //随访计划Id
        FollowUpPlanVO followUpPlanVO = null;
        try {
            CommonResponse<FollowUpPlanVO> commonResponse =   followupServiceApi.getDaPlanId(schedule.getSerialNumber());
            followUpPlanVO = commonResponse.isSuccess()?commonResponse.getData():null;
        }catch (Exception e){
            log.error("获取随访计划失败");
            return;
        }
        //发送消息添加日程
        addDetail(followUpPlanVO, schedule);
    }
    private PatientVO getPatientInfo(Long ucPatientId) {
        Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new PatientVO();
        }
    }

    public DoctorVO getDoctorInfoByUcId(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DoctorVO();
        }
    }
    @Override
    public void changeBdReminder(LocalDateTime timeFrom, LocalDateTime timeTo) {
        LambdaQueryWrapper<PatientMedicationSchedule> lambdaQueryWrapper =   new LambdaQueryWrapper<PatientMedicationSchedule>();
        lambdaQueryWrapper.eq(PatientMedicationSchedule::getEffectiveFlag,0)
                        .eq(PatientMedicationSchedule::getDeleteFlag,0)
                        .ge(timeTo!=null,PatientMedicationSchedule::getCreatedAt,timeTo)
                        .le(timeFrom!=null,PatientMedicationSchedule::getCreatedAt,timeFrom);
       List<PatientMedicationSchedule> patientMedicationScheduleList = patientMedicationScheduleMapper.selectList(lambdaQueryWrapper);
       if (CollectionUtils.isEmpty(patientMedicationScheduleList)){
           return;
       }
       Integer count = patientMedicationScheduleList.size();
       log.info("当前需要处理 :{}条",count);
       for (PatientMedicationSchedule schedule : patientMedicationScheduleList){
           log.info("当前处理第 :{}",count);
           try {
               // 先失效原来的，再新增一条
               loseEfficacySchedule(schedule);
               addReminderScheduleTheme(schedule);
           }catch (Exception e){
               log.info("处理失败 schedule:{}", JSONObject.toJSONString(schedule));
               log.info(e.getMessage());
               continue;
           }
       }
    }

    @Override
    public List<PatientMedicationSchedule> selectByTime(LocalDateTime timeFrom, LocalDateTime timeTo) {
        LambdaQueryWrapper<PatientMedicationSchedule> lambdaQueryWrapper =   new LambdaQueryWrapper<PatientMedicationSchedule>();
        lambdaQueryWrapper.eq(PatientMedicationSchedule::getEffectiveFlag,0)
                .eq(PatientMedicationSchedule::getDeleteFlag,0)
                .ge(timeTo!=null,PatientMedicationSchedule::getCreatedAt,timeTo)
                .le(timeFrom!=null,PatientMedicationSchedule::getCreatedAt,timeFrom);
      return Optional.ofNullable(patientMedicationScheduleMapper.selectList(lambdaQueryWrapper)).orElse(Collections.emptyList());
    }

    @Override
    public void changeBdReminder(PatientMedicationSchedule schedule){
        // 先失效原来的，再新增一条
        loseEfficacySchedule(schedule);
        addReminderScheduleTheme(schedule);
    }



    /**
     * 添加复诊提醒日程
     * @param followUpPlan
     */
    private void addDetail(FollowUpPlanVO followUpPlan, PatientMedicationSchedule schedule){
        try {
            ScheduleAddDTO scheduleAddDTO = new ScheduleAddDTO();
            scheduleAddDTO.setScheduleType(1);
            scheduleAddDTO.setPrescriptionType(schedule.getPrescriptionType());
            scheduleAddDTO.setPrescriptionId(schedule.getPrescriptionId());
            scheduleAddDTO.setUcDoctorId(schedule.getUcDoctorId());
            scheduleAddDTO.setUcPatientId(schedule.getUcPatientId());
            scheduleAddDTO.setDoctorId(schedule.getDoctorId());
            scheduleAddDTO.setPatientId(schedule.getPatientId());
            scheduleAddDTO.setDoctorName(getDoctorInfoByUcId(schedule.getUcDoctorId()).getName());
            PatientVO patientVO = getPatientInfo(schedule.getUcPatientId());
            String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
            scheduleAddDTO.setPatientName(patientName);
            if (schedule.getPlanEndDate()!=null){
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(schedule.getPlanEndDate());
                // 计算10点
                calendar.set(Calendar.HOUR_OF_DAY, 10);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                Date tClock = calendar.getTime();
                scheduleAddDTO.setScheduleTime(tClock);
            }else {
                log.error("用药计划 结束时间为空 schedule:{}",schedule);
                return;
            }
            scheduleAddDTO.setMedicationEndTime(schedule.getEndTime());
            scheduleAddDTO.setFollowUpPlanId(followUpPlan.getId());
            scheduleServiceApi.addScheduleTheme(scheduleAddDTO);
        }catch (Exception e){
            log.error("addReminderScheduleTheme error : {}", e.getMessage());
        }
    }


    private void loseEfficacySchedule(PatientMedicationSchedule schedule){
        log.info("失效日程 PatientMedicationSchedule:{}",schedule);
        //失效日程
        try {
            scheduleServiceApi.loseEfficacySchedule(schedule.getPrescriptionType(), schedule.getPrescriptionId());
        } catch (Exception e) {
            log.error("失效日程异常 id：{}", schedule.getPrescriptionId(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        // 查询线下处方
        DrMedicationRecomOffline recom = drMedicationRecomOfflineService.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getId, medicationPlanMqMsg.getRecomId()));
        if (null == recom) {
            log.error("根据参数未查询到处方相关信息：{}", medicationPlanMqMsg);
            return;
        }
//        if (activityPresRelationService.checkPreIsActivity(recom.getId(), PrescriptionConstant.PRES_OFFLINE)) {
//            log.error("临观处方不生成用药计划：{}", medicationPlanMqMsg);
//            return;
//        }
        // 查询有效未过期的用药计划
        PatientMedicationSchedule goingSchedule = getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(recom.getDoctorId(), recom.getPatientId());

        PatientMedicationSchedule schedule = buildPatientMedicationScheduleByOfflineRecom(recom, medicationPlanMqMsg);
        // 没有有效未过期的数据则直接插入有效未过期记录
        if (null == goingSchedule) {
            schedule.setEffectiveFlag(MedicationPlanConstant.EFFECTIVE);
            schedule.setExpiredFlag(MedicationPlanConstant.NOT_EXPIRED);
            patientMedicationScheduleMapper.insert(schedule);
            return;
        }

        // 原用药计划结束时间晚于新用药计划则插入无效已过期记录
        if (goingSchedule.getEndTime().getTime() > schedule.getEndTime().getTime()) {
            schedule.setEffectiveFlag(MedicationPlanConstant.INVALID);
            schedule.setExpiredFlag(MedicationPlanConstant.EXPIRED);
            patientMedicationScheduleMapper.insert(schedule);
            return;
        }

        // 新用药计划结束时间晚于原用药计划则插入无效已过期记录
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, goingSchedule.getId())
                .set(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.EXPIRED);
        patientMedicationScheduleMapper.update(null, updateWrapper);

        schedule.setEffectiveFlag(MedicationPlanConstant.EFFECTIVE);
        schedule.setExpiredFlag(MedicationPlanConstant.NOT_EXPIRED);
        patientMedicationScheduleMapper.insert(schedule);
    }

    /**
     * 构建线下处方用药计划实体类
     * @param recom
     * @param medicationPlanMqMsg
     * @return
     */
    private PatientMedicationSchedule buildPatientMedicationScheduleByOfflineRecom(DrMedicationRecomOffline recom, MedicationPlanMqMsg medicationPlanMqMsg) {
        PatientMedicationSchedule entity = new PatientMedicationSchedule();
        entity.setPrescriptionId(recom.getId());
        entity.setSerialNumber(recom.getSerialNumber());
        entity.setPrescriptionType(medicationPlanMqMsg.getRecomType());
        entity.setPatientId(recom.getPatientId());
        entity.setUcPatientId(recom.getUcPatientId());
        entity.setDoctorId(recom.getDoctorId());
        entity.setUcDoctorId(recom.getUcDoctorId());
        entity.setRecomCreatedAt(recom.getCreatedAt());
        entity.setBeginTime(medicationPlanMqMsg.getSignOrUploadDate());
        entity.setMedicationCycle(recom.getMedicineCycle());
        entity.setEndTime(DateUtil.addDays(entity.getBeginTime(), recom.getMedicineCycle()));
        if (recom.getMedicineCycle() >= 7) {
            entity.setPlanEndDate(DateUtil.addDays(entity.getEndTime(), -3));
        } else {
            entity.setPlanEndDate(entity.getEndTime());
        }
        return entity;
    }

}
