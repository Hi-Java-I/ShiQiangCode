package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkOrderUserTagMapper;
import com.drstrong.health.assistant.entity.WorkOrderUserTagEntity;
import com.drstrong.health.assistant.enums.AccessTypeEnum;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderUserTagDTO;
import com.drstrong.health.assistant.model.response.WorkOrderUserTagVO;
import com.drstrong.health.assistant.service.IWorkOrderUserTagService;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.mq.CallRecordMqMsg;
import com.drstrong.health.message.tccc.enums.BusinessTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description WorkOrderUserTagServiceImpl
 * @since 2024/11/21
 */
@Service
@Slf4j
public class WorkOrderUserTagServiceImpl extends ServiceImpl<WorkOrderUserTagMapper, WorkOrderUserTagEntity> implements IWorkOrderUserTagService {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Value("${sinfor.old.patient.need.duration:15}")
    private Integer sinforOldPatientNeedDuration;

    @Override
    public WorkOrderUserTagVO getWorkOrderUserTagByUserId(Integer businessType, Long ucUserId) {
        if (Objects.isNull(businessType) || Objects.isNull(ucUserId)) {
            return null;
        }
        WorkOrderUserTagEntity workOrderUserTagEntity = this.baseMapper.selectOne(new LambdaQueryWrapper<WorkOrderUserTagEntity>()
                .eq(WorkOrderUserTagEntity::getBusinessType, businessType)
                .eq(WorkOrderUserTagEntity::getUcUserId, ucUserId)
                .eq(WorkOrderUserTagEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (Objects.isNull(workOrderUserTagEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(workOrderUserTagEntity, WorkOrderUserTagVO.class);
    }

    @Override
    public void updateUserTag(WorkOrderUserTagDTO workOrderUserTagDTO) {
        String redisKey = "updateUserTag:" + workOrderUserTagDTO.getUcUserId().toString();
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, workOrderUserTagDTO.getUcUserId().toString(), 3, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("{}正在进行工单用户标签更新操作", workOrderUserTagDTO.getUcUserId());
            return;
        }
        WorkOrderUserTagEntity workOrderUserTagEntity = this.baseMapper.selectOne(new LambdaQueryWrapper<WorkOrderUserTagEntity>()
                .eq(WorkOrderUserTagEntity::getBusinessType, workOrderUserTagDTO.getBusinessType())
                .eq(WorkOrderUserTagEntity::getUcUserId, workOrderUserTagDTO.getUcUserId())
                .eq(WorkOrderUserTagEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (Objects.isNull(workOrderUserTagEntity)) {
            WorkOrderUserTagEntity tagEntity = BeanUtil.copyProperties(workOrderUserTagDTO, WorkOrderUserTagEntity.class);
            LocalDateTime now = LocalDateTime.now();
            tagEntity.setCreatedAt(now);
            tagEntity.setChangedAt(now);
            this.baseMapper.insert(tagEntity);
        } else {
            workOrderUserTagEntity.setBusinessType(workOrderUserTagDTO.getBusinessType());
            workOrderUserTagEntity.setUcUserId(workOrderUserTagDTO.getUcUserId());
            workOrderUserTagEntity.setAccessType(workOrderUserTagDTO.getAccessType());
            workOrderUserTagEntity.setBussinessId(workOrderUserTagDTO.getBussinessId());
            workOrderUserTagEntity.setTag(workOrderUserTagDTO.getTag());
            this.baseMapper.updateById(workOrderUserTagEntity);
        }
    }

    /**
     * 根据通话记录判定患者为老患者
     * 当前通话记录对应的工单信息包含签收工单 && 通话记录大于15秒  &&  新患者 && 被呼叫方是患者
     *
     * @param message
     */
    @Override
    public void handleSinforCallRecord(CallRecordMqMsg message) {
        if (Objects.isNull(message.getCallerType()) || ObjectUtil.notEqual(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getCallerType())) {
            return;
        }
        if (Objects.isNull(message.getCalleeType()) || ObjectUtil.notEqual(AccountTypeEnum.PATIENT.getValue(), message.getCalleeType())) {
            return;
        }
        if (Objects.isNull(message.getDuration()) || message.getDuration() < sinforOldPatientNeedDuration) {
            return;
        }
        if (Objects.isNull(message.getBusinessType()) || ObjectUtil.notEqual(BusinessTypeEnum.WORK_ORDER.getValue(), message.getBusinessType()) || StrUtil.isEmpty(message.getBusinessInfo())) {
            return;
        }
        List<Long> workOrderIds = JSONUtil.toList(message.getBusinessInfo(), Long.class);
        if (CollectionUtil.isEmpty(workOrderIds)) {
            return;
        }
        List<WorkOrderInfoRespDto> sinforWorkOrderList = workOrderCenterFeignPlus.queryWorkOrderByIds(workOrderIds).stream().filter(s -> s.getBusinessType().equals(WorkOrderBusinessTypeEnum.SIGN.getCode())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(sinforWorkOrderList)) {
            return;
        }
        Long ucUserId = message.getCalleeUcUserId();
        Boolean flag = Boolean.TRUE;
        for (WorkOrderInfoRespDto workOrderInfoRespDto : sinforWorkOrderList) {
            HealthExtraInfo info = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
            if (ucUserId.equals(info.getUcPatientId())) {
                flag = Boolean.FALSE;
            }
        }
        if (flag) {
            return;
        }
        WorkOrderUserTagVO workOrderUserTagVO = this.getWorkOrderUserTagByUserId(WorkOrderBusinessTypeEnum.SIGN.getCode(), ucUserId);
        if (Objects.isNull(workOrderUserTagVO) || ObjectUtil.notEqual(workOrderUserTagVO.getTag(), WorkOrderUserTagVO.OLD_PATIENT)) {
            WorkOrderUserTagDTO workOrderUserTagDTO = WorkOrderUserTagDTO.builder()
                    .ucUserId(ucUserId)
                    .businessType(WorkOrderBusinessTypeEnum.SIGN.getCode())
                    .accessType(AccessTypeEnum.ACCESS_TYPE_PHONE.getCode())
                    .bussinessId(message.getCdrId().toString())
                    .tag(WorkOrderUserTagVO.OLD_PATIENT)
                    .build();
            this.updateUserTag(workOrderUserTagDTO);
        }
    }

}
