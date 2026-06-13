package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkScheduleDao;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.drstrong.health.assistant.entity.WorkScheduleEntity;
import com.drstrong.health.assistant.model.request.schedule.SchedulePageRequest;
import com.drstrong.health.assistant.model.response.schedule.WorkScheduleVO;
import com.drstrong.health.assistant.service.IWorkScheduleService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ScheduleGenerateMqMsg;
import com.drstrong.health.common.mq.ScheduleModifyMqMsg;
import com.drstrong.health.common.utils.BeanMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 工作日程 服务实现类
 * </p>
 *
 * @author lx
 * @since 2022-08-13
 */
@Slf4j
@Service
public class WorkScheduleServiceImpl extends ServiceImpl<WorkScheduleDao, WorkScheduleEntity> implements IWorkScheduleService {

    @Override
    public Result<List<String>> getDayStatistics(Long ucOwnerId, Integer ownerType, String startTime, String endTime) {
        LambdaQueryWrapper<WorkScheduleEntity> queryWrapper = Wrappers.<WorkScheduleEntity>lambdaQuery()
                .eq(WorkScheduleEntity::getOwnerType, ownerType)
                .eq(WorkScheduleEntity::getUcOwnerId, ucOwnerId)
                .between(WorkScheduleEntity::getRemindTime, startTime, endTime)
                .select(WorkScheduleEntity::getRemindTime);
        List<WorkScheduleEntity> workScheduleEntityList = this.list(queryWrapper);
        Map<String, List<WorkScheduleEntity>> collect = workScheduleEntityList.stream()
                .collect(Collectors.groupingBy(workScheduleEntity -> DateUtil.format(workScheduleEntity.getRemindTime(), DatePattern.NORM_DATE_PATTERN)));
        return Result.success(new ArrayList<>(collect.keySet()));
    }

    @Override
    public Result<PageResult<WorkScheduleVO>> listOneDayWorkSchedule(SchedulePageRequest schedulePageRequest) {
        Integer pageNo = schedulePageRequest.getPageNo();
        Integer pageSize = schedulePageRequest.getPageSize();
        String date = schedulePageRequest.getDate();
        DateTime dateTime = DateUtil.parse(date);
        LambdaQueryWrapper<WorkScheduleEntity> queryWrapper = Wrappers.<WorkScheduleEntity>lambdaQuery()
                .eq(WorkScheduleEntity::getOwnerType, schedulePageRequest.getOwnerType())
                .eq(WorkScheduleEntity::getUcOwnerId, schedulePageRequest.getUcOwnerId())
                .between(WorkScheduleEntity::getRemindTime, DateUtil.beginOfDay(dateTime), DateUtil.endOfDay(dateTime))
                .orderByAsc(WorkScheduleEntity::getRemindTime);
        IPage<WorkScheduleEntity> entityIPage = this.page(new Page<>(pageNo, pageSize), queryWrapper);
        List<WorkScheduleEntity> workScheduleEntityList = entityIPage.getRecords();
        List<WorkScheduleVO> workScheduleVOS = BeanMapper.mapList(workScheduleEntityList, WorkScheduleEntity.class, WorkScheduleVO.class);
        return Result.success(new PageResult<>(workScheduleVOS, (int) entityIPage.getTotal(), pageNo, pageSize));
    }

    @Override
    public boolean generate(ScheduleGenerateMqMsg message) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeSave(message, stringBuilder)) {
            log.error("生成日程失败，原因：{}，参数：message={}", stringBuilder.toString(), message);
            return false;
        }
        WorkScheduleEntity workScheduleEntity = new WorkScheduleEntity();
        BeanUtils.copyProperties(message, workScheduleEntity);
        workScheduleEntity.setChangedBy(message.getCreatedBy());
        return this.save(workScheduleEntity);
    }

    private boolean checkBeforeSave(ScheduleGenerateMqMsg message, StringBuilder stringBuilder) {
        if (Objects.isNull(message.getBusinessType())) {
            stringBuilder.append("业务类型businessType为null");
            return false;
        }
        if (Objects.isNull(message.getBusinessId())) {
            stringBuilder.append("业务id为null");
            return false;
        }
        if (Objects.isNull(message.getOwnerId())) {
            stringBuilder.append("日程ownerId为null");
            return false;
        }
        if (Objects.isNull(message.getOwnerId())) {
            stringBuilder.append("日程ucOwnerId为null");
            return false;
        }
        if (Objects.isNull(message.getOwnerType())) {
            stringBuilder.append("日程ownerType为null");
            return false;
        }
        if (StringUtils.isEmpty(message.getTitle())) {
            stringBuilder.append("日程title为空");
            return false;
        }
        if (StringUtils.isEmpty(message.getContent())) {
            stringBuilder.append("日程content为空");
            return false;
        }
        if (Objects.isNull(message.getRemindTime())) {
            stringBuilder.append("日程remindTime为null");
            return false;
        }
        return true;
    }

    @Override
    public boolean update(ScheduleModifyMqMsg message) {
        Integer businessType = message.getBusinessType();
        String businessId = message.getBusinessId();
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeModify(businessType, businessId, stringBuilder)) {
            log.error("修改日程失败，原因：{}，参数：message={}", stringBuilder.toString(), message);
            return false;
        }
        LambdaUpdateWrapper<WorkScheduleEntity> updateWrapper = Wrappers.<WorkScheduleEntity>lambdaUpdate()
                .eq(WorkScheduleEntity::getBusinessType, businessType)
                .eq(WorkScheduleEntity::getBusinessId, businessId)
                .set(StringUtils.isNotEmpty(message.getContent()), WorkScheduleEntity::getContent, message.getContent())
                .set(StringUtils.isNotEmpty(message.getTitle()), WorkScheduleEntity::getTitle, message.getTitle())
                .set(StringUtils.isNotEmpty(message.getRemark()), WorkScheduleEntity::getRemark, message.getRemark())
                .set(Objects.nonNull(message.getRemindTime()), WorkScheduleEntity::getRemindTime, message.getRemindTime())
                .set(Objects.nonNull(message.getChangedBy()), WorkScheduleEntity::getChangedBy, message.getChangedBy());
        return this.update(updateWrapper);
    }

    @Override
    public boolean deleteByBusinessTypeAndId(Integer businessType, String businessId) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeModify(businessType, businessId, stringBuilder)) {
            log.error("删除日程失败，原因：{}，参数：businessType={} businessId={}", stringBuilder.toString(), businessType, businessId);
            return false;
        }
        LambdaUpdateWrapper<WorkScheduleEntity> updateWrapper = Wrappers.<WorkScheduleEntity>lambdaUpdate()
                .eq(WorkScheduleEntity::getBusinessType, businessType)
                .eq(WorkScheduleEntity::getBusinessId, businessId)
                .set(WorkScheduleEntity::getDeleteFlag, 1);
        return this.update(updateWrapper);
    }

    @Override
    public Result<WorkScheduleVO> selectByBusinessTypeAndId(Integer businessType, String businessId) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeModify(businessType, businessId, stringBuilder)) {
            log.error("根据唯一码查询日程失败，原因：{}，参数：businessType={} businessId={}", stringBuilder.toString(), businessType, businessId);
            return Result.failed("参数异常");
        }
        Wrapper<WorkScheduleEntity> queryWrapper = Wrappers.<WorkScheduleEntity>lambdaQuery()
                .eq(WorkScheduleEntity::getBusinessId, businessId)
                .eq(WorkScheduleEntity::getBusinessType, businessType)
                .eq(WorkScheduleEntity::getDeleteFlag, 0);
        WorkScheduleEntity workScheduleEntity = this.getOne(queryWrapper);
        log.info("根据唯一码查询日程workScheduleEntity:{}", workScheduleEntity);
        if (Objects.isNull(workScheduleEntity)){
            return Result.success();
        }
        WorkScheduleVO workScheduleVO = new WorkScheduleVO();
        BeanUtils.copyProperties(workScheduleEntity, workScheduleVO);
        log.info("根据唯一码查询日程workScheduleVO:{}", workScheduleVO);
        return Result.success(workScheduleVO);
    }

    private boolean checkBeforeModify(Integer businessType, String businessId, StringBuilder stringBuilder) {
        if (Objects.isNull(businessType)) {
            stringBuilder.append("业务类型businessType为null");
            return false;
        }
        if (Objects.isNull(businessId)) {
            stringBuilder.append("业务id为null");
            return false;
        }
        return true;
    }
}
