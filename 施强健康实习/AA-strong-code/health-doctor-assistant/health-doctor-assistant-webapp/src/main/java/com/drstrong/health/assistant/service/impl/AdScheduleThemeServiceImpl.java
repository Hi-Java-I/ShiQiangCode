package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.bo.LeTaoScheduleCountBO;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.ScheduleConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.dao.AdScheduleThemeDao;
import com.drstrong.health.assistant.entity.AdScheduleThemeEntity;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.dto.ScheduleDelDTO;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeDetailVO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.service.IAdScheduleThemeService;
import com.drstrong.health.common.constant.FollowUpConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ReminderCreateEventMqMsg;
import com.drstrong.health.common.mq.ReminderInvalidEventMqMsg;
import com.drstrong.health.common.mq.ScheduleHandleMqMsg;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MassGroupInfoVO;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mysql.cj.xdevapi.Collection;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 日程信息表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
@Service
@Slf4j
public class AdScheduleThemeServiceImpl extends ServiceImpl<AdScheduleThemeDao, AdScheduleThemeEntity> implements IAdScheduleThemeService {

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private RedisUtils redisUtil;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Autowired
    private IFollowFeignClient followFeignClient;

    private static final String UN_READ_NUM_KEY = "ad:schedule:un_read_count:";

    @Autowired
    @Qualifier("genericRedisTemplate")
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean addSchedultTheme(ScheduleAddDTO dto) {
        dto = beforeReminder(dto);
        if (Objects.nonNull(dto.getUcDoctorId()) && Objects.nonNull(dto.getUcPatientId())) {
            CommonResponse<MassGroupInfoVO> imResponse = imServiceApi.getPrivateGroupByOwnerId(dto.getUcPatientId(), dto.getUcDoctorId());
            if (imResponse.isSuccess()) {
                dto.setPrivateGroupId(Optional.ofNullable(imResponse.getData()).map(g -> g.getGroupId()).orElse(StringUtils.EMPTY));
            }
        }
        AdScheduleThemeEntity scheduleThemeEntity = BeanMapper.map(dto, AdScheduleThemeEntity.class);
        boolean saveResult = this.save(scheduleThemeEntity);
        if (saveResult && Objects.nonNull(dto.getBdUcId())) {
            incrScheduleUnReadCount(dto.getBdUcId(), dto.getScheduleTime());
        }
        return saveResult;
    }

    private ScheduleAddDTO beforeReminder(ScheduleAddDTO dto) {
        if (!Objects.equals(dto.getScheduleType(), ScheduleConstant.SCHEDULE_TYPE_REMINDER)) {
            return dto;
        }
        Assert.isFalse(dto.getPrescriptionId() == null, () -> new BusinessException("处方不存在"));
        // 应产品需求 复诊提醒日程新增日程不删除原有日程 （复诊预约优化）迭代新增
//        LambdaQueryWrapper<AdScheduleThemeEntity> queryWrapper = Wrappers.<AdScheduleThemeEntity>lambdaQuery()
//                .eq(AdScheduleThemeEntity::getScheduleType, ScheduleConstant.SCHEDULE_TYPE_REMINDER)
//                .eq(AdScheduleThemeEntity::getUcDoctorId, dto.getUcDoctorId())
//                .eq(AdScheduleThemeEntity::getUcPatientId, dto.getUcPatientId())
//                .le(AdScheduleThemeEntity::getMedicationEndTime, dto.getMedicationEndTime())
//                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
//                .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID);
//        List<AdScheduleThemeEntity> list = this.list(queryWrapper);
        dto.setScheduleThemeName(getScheduleThemeName(dto));
        dto.setBdUcId(ObjectUtil.isNotNull(dto.getBdUcId()) ? dto.getBdUcId() : getBdUcIdByUcDoctorId(dto.getUcDoctorId()));
// 应产品需求 复诊提醒日程新增日程不删除原有日程 （复诊预约优化）迭代新增
        //        if (CollectionUtils.isNotEmpty(list)) {
//            for (AdScheduleThemeEntity entity : list) {
//                //复诊预约优化 删除
//                // invalidEvent(entity.getUcDoctorId(), entity.getUcPatientId());
//                // 失效日程
//                loseEfficacyScheduleById(entity.getId());
//            }
//        }
        return dto;
    }

    private Long getBdUcIdByUcDoctorId(Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId)) {
            return 0L;
        }
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByUcId(ucDoctorId);
        if (Objects.isNull(bsUserInfoVO)) {
            return 0L;
        }
        return bsUserInfoVO.getUcUserId();
    }

    private String getScheduleThemeName(ScheduleAddDTO dto) {
        if (Objects.equals(dto.getScheduleType(), ScheduleConstant.SCHEDULE_TYPE_REMINDER)) {
            String timeName = "即将";
//            LocalDate medicationEndTimeLocalDate = dto.getMedicationEndTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//            LocalDate scheduleTimeLocalDate = dto.getScheduleTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//            if(medicationEndTimeLocalDate.isEqual(scheduleTimeLocalDate)) {
//                timeName = "今天";
//            } else {
//                timeName = "3天后";
//            }
            return String.format(DoctorAssistantConstant.SCHEDULE_THEMENAME_TEMPLATE, timeName, dto.getPatientName());
        }
        return StringUtils.EMPTY;
    }

    private void invalidEvent(Long ucDoctorId, Long ucPatientId) {
        ReminderInvalidEventMqMsg reminderInvalidEventMqMsg = ReminderInvalidEventMqMsg.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .invalidType(1)
                .build();
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.REMINDER_INVALID_EVENT);
        request.setRequest(reminderInvalidEventMqMsg);
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public boolean delScheduleThemeById(ScheduleDelDTO dto) {
        AdScheduleThemeEntity scheduleTheme = this.getById(dto.getId());
        Assert.isFalse(scheduleTheme == null, () -> new BusinessException("日程不存在"));
        boolean update = this.update((Wrappers.<AdScheduleThemeEntity>lambdaUpdate().eq(AdScheduleThemeEntity::getId, scheduleTheme.getId())
                .set(AdScheduleThemeEntity::getDelFlag, 1)
                .set(AdScheduleThemeEntity::getChangedAt, DateUtil.getCurrentDate())
                .set(Objects.nonNull(dto.getUcUserId()), AdScheduleThemeEntity::getChangedBy, dto.getUcUserId())
        ));
        if (update) {
            decrScheduleUnReadCount(scheduleTheme.getBdUcId(), scheduleTheme.getScheduleTime());
        }
        return update;
    }

    @Override
    public List<ScheduleThemeVO> querySchedultByBdId(Long bdUcId, LocalDate scheduleDate) {
        LambdaQueryWrapper<AdScheduleThemeEntity> queryWrapper = Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                .eq(AdScheduleThemeEntity::getBdUcId, bdUcId)
                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID);
        if (Objects.nonNull(scheduleDate)) {
            queryWrapper.between(AdScheduleThemeEntity::getScheduleTime, scheduleDate, LocalDateTime.of(scheduleDate, LocalTime.MAX).withNano(0));
        }
        List<AdScheduleThemeEntity> list = this.list(queryWrapper);
        List<ScheduleThemeVO> scheduleThemeVOList = BeanMapper.mapList(list, AdScheduleThemeEntity.class, ScheduleThemeVO.class);
        //清空当日未读日程数
        LocalDate t = LocalDate.now();
        if (Objects.nonNull(scheduleDate) && t.equals(scheduleDate)) {
            log.info("查询当日日程,清空日程未读数");
            clearTodayScheduleUnReadCount(bdUcId, scheduleDate);
        }
        return scheduleThemeVOList;
    }

    @Override
    public ScheduleThemeVO querySchedultById(Long id) {
        AdScheduleThemeEntity adScheduleThemeEntity = this.getById(id);
        return BeanMapper.map(adScheduleThemeEntity, ScheduleThemeVO.class);
    }

    @Override
    public ScheduleThemeDetailVO queryDetailScheduleById(Long id) {
        AdScheduleThemeEntity adScheduleThemeEntity = this.getById(id);
        return BeanMapper.map(adScheduleThemeEntity, ScheduleThemeDetailVO.class);
    }

    @Override
    public Map<Object, Object> queryScheduleUnReadCount(Long bdUcId, LocalDate scheduleDate) {
        String key = RedisKeyGenerator.genAdScheduleUnReadCount(bdUcId);
        Map<Object, Object> resultMap = new HashMap<>();
        if (Objects.isNull(scheduleDate)) {
            resultMap = redisUtil.hmget(key);
        } else {
            String item = scheduleDate.format(DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT));
            Object o = redisUtil.hget(key, item);
            resultMap.put(item, o);
        }
        return resultMap;
    }

    @Override
    public void clearPastScheduleUnReadCount() {
        // 1.通过 scan 命令获取指定 key,每次最多扫描 500 个,
        List<String> keyResultList = scanKeys("*" + UN_READ_NUM_KEY + "*", 500);
        if (CollectionUtils.isEmpty(keyResultList)) {
            log.info("[定时任务]清空BD过去日程未读数,未查询到需要清除的数据,不处理");
            return;
        }
        // 2.循环处理
        // FIXME 张振武 delMap 的格式不对,如果有很多 key 要删除呢?这里只会删除最后一个,应该是 Map<String, List<String>> 才对
        Map<String, String> delMap = new HashMap<>();
        LocalDate todayDate = LocalDate.now();
        keyResultList.forEach(key -> {
            Map<Object, Object> mapValue = redisUtil.hmget(key);
            mapValue.forEach((k, y) -> {
                LocalDate keyDate = LocalDate.parse(k.toString());
                if (!keyDate.isAfter(todayDate)) {
                    delMap.put(key, (String) k);
                }
            });
        });
        if (CollectionUtil.isEmpty(delMap)) {
            log.info("[定时任务]清空BD过去日程未读数,没有找到符合条件的数据,不处理");
            return;
        }
        List<Object> results = redisTemplate.executePipelined(new SessionCallback<Object>() {
            @Override
            public Object execute(RedisOperations redisOperations) throws DataAccessException {
                delMap.forEach((k, y) -> {
                    redisOperations.opsForHash().delete(k, y);
                    log.info("清空BD过去日程未读数:bdUcId:{},日期:{}", k, y);
                });
                return null;
            }
        });
    }

    @Override
    public boolean loseEfficacyScheduleById(Long adScheduleThemeId) {
        boolean result = Boolean.FALSE;
        AdScheduleThemeEntity scheduleThemeEntity = this.getById(adScheduleThemeId);
        if (Objects.nonNull(scheduleThemeEntity)) {
            scheduleThemeEntity.setScheduleEffective(1);
            scheduleThemeEntity.setChangedAt(DateUtil.getCurrentDate());
            result = this.updateById(scheduleThemeEntity);
            decrScheduleUnReadCount(scheduleThemeEntity.getBdUcId(), scheduleThemeEntity.getScheduleTime());
        }
        return result;
    }

    @Override
    public boolean loseEfficacySchedule(Integer presType, Long presId) {
        log.info("loseEfficacySchedule presType:{},presId:{}", presType, presId);
        boolean result = Boolean.FALSE;
        List<AdScheduleThemeEntity> list = this.list(Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                .eq(AdScheduleThemeEntity::getPrescriptionType, presType)
                .eq(AdScheduleThemeEntity::getPrescriptionId, presId)
                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .ne(AdScheduleThemeEntity::getScheduleEffective, 1)
        );
        if(CollectionUtils.isNotEmpty(list)){
            for (AdScheduleThemeEntity scheduleThemeEntity : list) {
                scheduleThemeEntity.setChangedAt(DateUtil.getCurrentDate());
                scheduleThemeEntity.setScheduleEffective(1);
                decrScheduleUnReadCount(scheduleThemeEntity.getBdUcId(), scheduleThemeEntity.getScheduleTime());
            }
            result = this.updateBatchById(list);
        }
        return result;
    }

    @Override
    public void createReminderWorkOrder() {
        LocalDate now = LocalDate.now().minusDays(1);
        LambdaQueryWrapper<AdScheduleThemeEntity> queryWrapper = Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                .eq(AdScheduleThemeEntity::getScheduleType, ScheduleConstant.SCHEDULE_TYPE_REMINDER)
                .between(AdScheduleThemeEntity::getScheduleTime, LocalDateTime.of(now, LocalTime.MIN), LocalDateTime.of(now, LocalTime.MAX).withNano(0))
                .isNotNull(AdScheduleThemeEntity::getUcDoctorId)
                .isNotNull(AdScheduleThemeEntity::getUcPatientId)
                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID);
        List<AdScheduleThemeEntity> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (AdScheduleThemeEntity entity : list) {
            log.info("createReminderWorkOrder  AdScheduleThemeEntity:{}", JSONObject.toJSONString(entity));
            // 2023-03-16 liping 没有随访计划或者随访状态为已取消，不生成复诊提醒工单
            if (Objects.equals(entity.getFollowUpPlanId(), 0L)) {
                continue;
            }
            CommonResponse<Integer> commonResponse = followFeignClient.getStatusById(entity.getFollowUpPlanId());
            if (commonResponse.isSuccess() && Objects.equals(commonResponse.getData(), FollowUpConstant.PLAN_STATUS_CANCEL)) {
                continue;
            }
            CommonResponse<PatientGroupChatIdDTO> groupChatIdResponse = imServiceApi.getPatientGroupChatId(entity.getUcPatientId(), entity.getUcDoctorId());
            if (groupChatIdResponse.isSuccess()) {
                PatientGroupChatIdDTO groupChatIdDTO = groupChatIdResponse.getData();
                String groupId = groupChatIdDTO.getGroupId();
                String privateGroupId = groupChatIdDTO.getPrivateGroupId();
                Long bdUcId = entity.getBdUcId();
                Long startTime = com.drstrong.health.assistant.util.DateUtil.getStartOrEndDateOfDay(entity.getScheduleTime(), Boolean.TRUE).getTime();
                Long endTime = com.drstrong.health.assistant.util.DateUtil.getStartOrEndDateOfDay(entity.getScheduleTime(), Boolean.FALSE).getTime();
                CommonResponse<Boolean> msgResponse = imChatRecordApi.bdWhetherReplyMessage(groupId, bdUcId, startTime, endTime);
                if (msgResponse.isSuccess() && Boolean.FALSE.equals(msgResponse.getData())) {
                    continue;
                }
                if (StringUtils.isNotEmpty(privateGroupId)) {
                    CommonResponse<Boolean> privateChatResponse = imChatRecordApi.bdWhetherReplyMessage(privateGroupId, bdUcId, startTime, endTime);
                    if(privateChatResponse.isSuccess() && Boolean.FALSE.equals(privateChatResponse.getData())){
                        continue;
                    }
                }
                // BD没有拨打过虚拟电话
                List<CdrVO> cdrVOList = workOrderEventParent.findListByUcCallerIdAndUcCalleeIdOneWay(startTime,endTime,bdUcId,entity.getUcPatientId(),0L);
                if (CollectionUtils.isNotEmpty(cdrVOList)){
                    log.info("BD拨打过虚拟电话 AdScheduleThemeEntity:{}", JSONObject.toJSONString(entity));
                    continue;
                }
                // BD未曾点击过复诊提醒日程中“去处理”
                if (Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyGenerator.genAdAssistantReminderCreate(String.valueOf(entity.getFollowUpPlanId()))))){
                    log.info("bd 点击过代办 AdScheduleThemeEntity:{}", JSONObject.toJSONString(entity));
                    continue;
                }
                ids.add(entity.getId());
                reminderCreateEvent(entity);
            }
        }
        if (CollectionUtils.isNotEmpty(ids)) {
            log.info("创建复诊代提醒工单,时间:{},日程ids:{}", now.format(DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT)), StringUtils.join(ids, ","));
        }
    }

    @Override
    public void bdScheduleHandle(ScheduleHandleMqMsg msg) {
        switch (msg.getOperationType()) {
            case ScheduleConstant.UN_BINDING:
                unBindingScheduleHandle(msg);
                break;
            case ScheduleConstant.REBINDING:
                reBindingScheduleHandle(msg);
                break;
            case ScheduleConstant.NEW_BINDING:
                newBindingScheduleHandle(msg);
                break;
            default:
                log.error("bdScheduleHandle 未匹配到合适操作类型, operationType={}", msg.getOperationType());
        }
    }

    @Override
    public List<LeTaoScheduleCountBO> bdScheduleCountWithDate(LocalDate date) {
        List<LeTaoScheduleCountBO> countBOList = new ArrayList<>();
        List<AdScheduleThemeEntity> scheduleList = this.list(Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID)
                .between(AdScheduleThemeEntity::getScheduleTime, date, LocalDateTime.of(date, LocalTime.MAX).withNano(0))
                .select(AdScheduleThemeEntity::getId, AdScheduleThemeEntity::getBdUcId, AdScheduleThemeEntity::getId)
        );
        if (CollectionUtils.isNotEmpty(scheduleList)) {
            Set<Long> setUcIds = scheduleList.stream().map(AdScheduleThemeEntity::getBdUcId).collect(Collectors.toSet());
            List<Long> ucIds = new ArrayList<>(setUcIds);
            //数据大,分100个一组查询
            List<List<Long>> groupUcIds = Lists.partition(ucIds,100);
            List<BsUserInfoVO> bsUserInfoVOList = new ArrayList<>();
            groupUcIds.forEach(ids -> {
                //TODO 后期优化改为POST请求
                Result<List<BsUserInfoVO>> result = ucUserFacade.selectByUcUserIds(ids);
                if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                    bsUserInfoVOList.addAll(result.getData());
                }
            });
            if (CollectionUtils.isNotEmpty(bsUserInfoVOList)) {
                Map<Long, BsUserInfoVO> userInfoVOMap = bsUserInfoVOList.stream().collect(Collectors.toMap(BsUserInfoVO::getUcUserId, v -> v));
                Map<Long, List<AdScheduleThemeEntity>> listMap = scheduleList.stream().collect(Collectors.groupingBy(AdScheduleThemeEntity::getBdUcId));
                for (Map.Entry<Long, List<AdScheduleThemeEntity>> entry : listMap.entrySet()) {
                    BsUserInfoVO bsUserInfoVO = userInfoVOMap.get(entry.getKey());
                    if (Objects.nonNull(bsUserInfoVO)) {
                        LeTaoScheduleCountBO bo = new LeTaoScheduleCountBO(entry.getKey(), bsUserInfoVO.getErpId(), entry.getValue().size());
                        countBOList.add(bo);
                    }
                }
            }
        }
        return countBOList;
    }

    private void unBindingScheduleHandle(ScheduleHandleMqMsg msg) {
        Long bdUcId = bdId2BdUcId(msg.getOldRepresentId());
        log.info("bd解绑医生，ucId:{}", bdUcId);
        if (Objects.nonNull(bdUcId)) {
            Date date = DateUtil.getCurrentDate();
            LocalDate localDate = LocalDate.now();
            List<AdScheduleThemeEntity> scheduleList = this.list(Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                    .eq(AdScheduleThemeEntity::getBdUcId, bdUcId)
                    .in(AdScheduleThemeEntity::getDoctorId, msg.getClientIdList())
                    .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                    .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID));
            if (CollectionUtils.isNotEmpty(scheduleList)) {
                //批量减去相关日程未读数
                List<Object> objects = cachePipelinedHandle(scheduleList, bdUcId, ScheduleConstant.DECR_AD_SCHEDULE_UNREAD_NUM);
                scheduleList.forEach(s -> {
                    if (Objects.equals(ScheduleConstant.SCHEDULE_TYPE_HAND, s.getScheduleType()) || scheduleTimeCompareWithLocaDate(s.getScheduleTime(), localDate)) {
                        s.setDelFlag(ScheduleConstant.YES_DEL_FLAG);
                    }
                    s.setChangedAt(date);
                    s.setBdUcId(0L);
                });
                this.updateBatchById(scheduleList);
            }
        }
    }

    private void reBindingScheduleHandle(ScheduleHandleMqMsg msg) {
        Long oldBdUcId = bdId2BdUcId(msg.getOldRepresentId());
        Long newBdUcId = bdId2BdUcId(msg.getNewRepresentId());
        if (Objects.isNull(oldBdUcId) || Objects.isNull(newBdUcId)) {
            return;
        }
        log.info("bd换绑医生,oldBdId:{},newBdId:{}", msg.getOldRepresentId(), msg.getNewRepresentId());
        List<AdScheduleThemeEntity> scheduleList = this.list(Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                .eq(AdScheduleThemeEntity::getBdUcId, oldBdUcId)
                .in(AdScheduleThemeEntity::getDoctorId, msg.getClientIdList())
                .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID)
        );
        if (CollectionUtils.isNotEmpty(scheduleList)) {
            Date date = DateUtil.getCurrentDate();
            LocalDate localDate = LocalDate.now();
            List<Object> objects = redisTemplate.executePipelined(new SessionCallback<Object>() {
                @Override
                public Object execute(RedisOperations redisOperations) throws DataAccessException {
                    scheduleList.forEach(s -> {
                        String hashKey = DateUtil.formatDate(s.getScheduleTime(), DateUtil.DATE_FORMAT);
                        String oldBdkey = RedisKeyGenerator.genAdScheduleUnReadCount(oldBdUcId);
                        String newBdkey = RedisKeyGenerator.genAdScheduleUnReadCount(newBdUcId);
                        redisOperations.opsForHash().increment(oldBdkey, hashKey, ScheduleConstant.DECR_AD_SCHEDULE_UNREAD_NUM);
                        if (!Objects.equals(ScheduleConstant.SCHEDULE_TYPE_HAND, s.getScheduleType()) && !scheduleTimeCompareWithLocaDate(s.getScheduleTime(), localDate)) {
                            redisOperations.opsForHash().increment(newBdkey, hashKey, ScheduleConstant.INCR_AD_SCHEDULE_UNREAD_NUM);
                        }
                    });
                    return null;
                }
            });
            scheduleList.forEach(s -> {
                if (Objects.equals(ScheduleConstant.SCHEDULE_TYPE_HAND, s.getScheduleType()) || scheduleTimeCompareWithLocaDate(s.getScheduleTime(), localDate)) {
                    s.setDelFlag(ScheduleConstant.YES_DEL_FLAG);
                } else {
                    s.setBdUcId(newBdUcId);
                }
                s.setChangedAt(date);
            });
            this.updateBatchById(scheduleList);
        }
    }

    private void newBindingScheduleHandle(ScheduleHandleMqMsg msg) {
        log.info("bd新绑定医生,bdId:{}", msg.getNewRepresentId());
        if (Objects.nonNull(msg.getNewRepresentId()) && CollectionUtils.isNotEmpty(msg.getClientIdList())) {
            List<AdScheduleThemeEntity> scheduleList = this.list(
                    Wrappers.<AdScheduleThemeEntity>lambdaQuery()
                            .in(AdScheduleThemeEntity::getDoctorId, msg.getClientIdList())
                            .in(AdScheduleThemeEntity::getScheduleType, Arrays.asList(ScheduleConstant.SCHEDULE_TYPE_REMINDER, ScheduleConstant.SCHEDULE_TYPE_RESERVATION))
                            .ge(AdScheduleThemeEntity::getScheduleTime, LocalDateTime.of(LocalDate.now(), LocalTime.MIN))
                            .eq(AdScheduleThemeEntity::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                            .eq(AdScheduleThemeEntity::getScheduleEffective, ScheduleConstant.VALID)
            );
            if (CollectionUtils.isNotEmpty(scheduleList)) {
                Long bdUcId = bdId2BdUcId(msg.getNewRepresentId());
                //批量增加相关日程未读数
                List<Object> objects = cachePipelinedHandle(scheduleList, bdUcId, ScheduleConstant.INCR_AD_SCHEDULE_UNREAD_NUM);
                scheduleList.forEach(s -> {
                    s.setChangedAt(DateUtil.getCurrentDate());
                    s.setBdUcId(bdUcId);
                });
                this.updateBatchById(scheduleList);
            }
        }
    }

    private void incrScheduleUnReadCount(Long ucUserId, Date scheduleDate) {
        if (!scheduleTimeCompareWithLocaDate(scheduleDate, LocalDate.now())) {
            String key = RedisKeyGenerator.genAdScheduleUnReadCount(ucUserId);
            String hashKey = DateUtil.formatDate(scheduleDate, DateUtil.DATE_FORMAT);
            redisUtil.hincr(key, hashKey, ScheduleConstant.INCR_AD_SCHEDULE_UNREAD_NUM);
        }
    }

    private void decrScheduleUnReadCount(Long ucUserId, Date scheduleDate) {
        String key = RedisKeyGenerator.genAdScheduleUnReadCount(ucUserId);
        String hashKey = DateUtil.formatDate(scheduleDate, DateUtil.DATE_FORMAT);
        redisUtil.hdecr(key, hashKey, ScheduleConstant.INCR_AD_SCHEDULE_UNREAD_NUM);
    }

    private void clearTodayScheduleUnReadCount(Long ucUserId, LocalDate scheduleDate) {
        String key = RedisKeyGenerator.genAdScheduleUnReadCount(ucUserId);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT);
        String dateStr = scheduleDate.format(dtf);
        redisUtil.hdel(key, dateStr);
    }

    private void reminderCreateEvent(AdScheduleThemeEntity entity) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        ReminderCreateEventMqMsg mqMsg = ReminderCreateEventMqMsg.builder()
                .ucDoctorId(entity.getUcDoctorId())
                .ucPatientId(entity.getUcPatientId())
                .prescriptionId(entity.getPrescriptionId())
                .prescriptionType(entity.getPrescriptionType())
                .follUpPlanId(entity.getFollowUpPlanId())
                .medicationEndTime(entity.getMedicationEndTime())
                .build();
        request.setEventName(WorkOrderEventConstant.REMINDER_CREATE_EVENT);
        request.setRequest(mqMsg);
        workOrderEventService.sendEventHandle(request);
    }

    private Long bdId2BdUcId(Long businessId) {
        Long ucBusinessId = null;
        Result<BsUserInfoVO> voResult = ucUserFacade.selectById(businessId);
        if (voResult.isSuccess()) {
            ucBusinessId = voResult.getData().getUcUserId();
        }
        return ucBusinessId;
    }

    private List<Object> cachePipelinedHandle(List<AdScheduleThemeEntity> scheduleList, Long bdUcId, Integer num) {
        List<Object> objects = redisTemplate.executePipelined(new SessionCallback<Object>() {
            @Override
            public Object execute(RedisOperations redisOperations) throws DataAccessException {
                scheduleList.forEach(s -> {
                    String key = RedisKeyGenerator.genAdScheduleUnReadCount(bdUcId);
                    String hashKey = DateUtil.formatDate(s.getScheduleTime(), DateUtil.DATE_FORMAT);
                    redisOperations.opsForHash().increment(key, hashKey, num);
                });
                return null;
            }
        });
        return objects;
    }

    private boolean scheduleTimeCompareWithLocaDate(Date scheduleTime, LocalDate localDate) {
        boolean result = false;
        if (Objects.nonNull(scheduleTime)) {
            result = scheduleTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isBefore(localDate);
        }
        return result;
    }

    /**
     * 执行 scan 命令,每次扫描的个数不易过大,否则容易导致 redis 出现cpu或内存飙升等情况
     *
     * @author liuqiuyi
     * @date 2025/7/26 15:47
     */
    public List<String> scanKeys(String pattern, int count) {
        List<String> keyResultList = redisTemplate.execute((RedisCallback<List<String>>) connection -> {
            List<String> keys = new ArrayList<>();
            ScanOptions options = ScanOptions.scanOptions()
                    .match(pattern)
                    .count(count)
                    .build();
            try (Cursor<byte[]> cursor = connection.scan(options)) {
                while (cursor.hasNext()) {
                    keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                }
            } catch (Exception e) {
                log.error("Redis SCAN failed, pattern: {}", pattern, e);
            }
            return keys;
        });
        log.info("本次扫描到 {} 个key, 关键字为: {}", CollectionUtil.isEmpty(keyResultList) ? 0 : keyResultList.size(), pattern);
        return keyResultList;
    }
}
