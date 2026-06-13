package com.drstrong.health.assistant.service.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.DaWorkOrderDataRecordDao;
import com.drstrong.health.assistant.dto.DaWorkOrderDataRecordDTO;
import com.drstrong.health.assistant.entity.DaWorkOrderDataRecordEntity;
import com.drstrong.health.assistant.service.IDaWorkOrderDataRecordService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: DaWorkOrderDataRecordServiceImpl
 * @Author:fant
 * @Description: 推送工单引擎记录表serviceImpl
 * @Date:Create in 16:17 2023/8/26
 */
@Service
@Slf4j
public class DaWorkOrderDataRecordServiceImpl extends ServiceImpl<DaWorkOrderDataRecordDao, DaWorkOrderDataRecordEntity> implements IDaWorkOrderDataRecordService {

    @Autowired
    private DaWorkOrderDataRecordDao daWorkOrderDataRecordDao;

    @Override
    public List<DaWorkOrderDataRecordEntity> getByTypeAndCreatedAt(Integer workOrderBusinessType, Date createdAt) {
        if(null == workOrderBusinessType || null == createdAt){
            return Lists.newArrayList();
        }

        List<DaWorkOrderDataRecordEntity> resultList = daWorkOrderDataRecordDao.findByTypeAndCreatedAt(workOrderBusinessType,createdAt);
        return resultList;
    }

    @Override
    public List<DaWorkOrderDataRecordEntity> getFollowUpRemindData() {
        return getByTypeAndCreatedAt(WorkOrderBusinessType.REMINDER.getCode(), new Date());
    }

    @Override
    public Integer updateDelDateWorkOrderDataRecord(@Param("workBusinessType") Integer workBusinessType){
        log.info("删除当日重复数据 workBusinessType:{}",workBusinessType);
        Integer count = daWorkOrderDataRecordDao.updateDelDateWorkOrderDataRecord(workBusinessType,DaWorkOrderDataRecordEntity.WORK_ORDER_STATUS_PRE,new Date());
        log.info("删除当日重复数据 success count:{}",count);
        return count;
    }


    @Override
    public void updateWorkOrderDataRecord(DaWorkOrderDataRecordDTO daWorkOrderDataRecordDTO, Integer workOrderStatus) {
        this.update(new LambdaUpdateWrapper<DaWorkOrderDataRecordEntity>()
                .set(DaWorkOrderDataRecordEntity::getChangedAt,new Date())
                .set(DaWorkOrderDataRecordEntity::getWorkOrderStatus,workOrderStatus)

                .eq(DaWorkOrderDataRecordEntity::getDelFlag,Boolean.FALSE)
                .eq(DaWorkOrderDataRecordEntity::getWorkOrderEventName,daWorkOrderDataRecordDTO.getWorkOrderEventName())
                .eq(DaWorkOrderDataRecordEntity::getBusinessType,daWorkOrderDataRecordDTO.getBusinessType())
                .eq(DaWorkOrderDataRecordEntity::getBusinessId,daWorkOrderDataRecordDTO.getBusinessId())

                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getWorkOrderBusinessType()),DaWorkOrderDataRecordEntity::getWorkOrderBusinessType,daWorkOrderDataRecordDTO.getWorkOrderBusinessType())
                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getPatientId()),DaWorkOrderDataRecordEntity::getPatientId,daWorkOrderDataRecordDTO.getPatientId())
                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getUcPatientId()),DaWorkOrderDataRecordEntity::getUcPatientId,daWorkOrderDataRecordDTO.getUcPatientId())
                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getDoctorId()),DaWorkOrderDataRecordEntity::getDoctorId,daWorkOrderDataRecordDTO.getDoctorId())
                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getUcDoctorId()),DaWorkOrderDataRecordEntity::getUcDoctorId,daWorkOrderDataRecordDTO.getUcDoctorId())
                .eq(Objects.nonNull(daWorkOrderDataRecordDTO.getPatientId()),DaWorkOrderDataRecordEntity::getPatientId,daWorkOrderDataRecordDTO.getPatientId())
        );
    }

    @Override
    public void updateWorkOrderDataRecordByIds(List<Long> ids, Integer workOrderStatus) {
        if (CollectionUtils.isEmpty(ids)) return;
        this.update(new LambdaUpdateWrapper<DaWorkOrderDataRecordEntity>()
                .set(DaWorkOrderDataRecordEntity::getChangedAt,new Date())
                .set(DaWorkOrderDataRecordEntity::getWorkOrderStatus,workOrderStatus)

                .eq(DaWorkOrderDataRecordEntity::getDelFlag,Boolean.FALSE)
                .in(DaWorkOrderDataRecordEntity::getId,ids)
        );
    }
}
