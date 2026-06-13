package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.cure.entity.ConsultReservationConfirmRecord;
import com.drstrong.health.cure.mapper.ConsultReservationConfirmRecordMapper;
import com.drstrong.health.cure.service.IConsultReservationConfirmRecordService;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;

/**
 * <p>
 * 咨询预约信息确认记录表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-12
 */
@Service
public class ConsultReservationConfirmRecordServiceImpl extends ServiceImpl<ConsultReservationConfirmRecordMapper, ConsultReservationConfirmRecord> implements IConsultReservationConfirmRecordService {

    @Override
    @Transactional
    public ConsultReservationConfirmRecord saveConfirmRecord(Long consultReservationInfoId, LocalDateTime sourceConfirmTime, LocalDateTime confirmTime, Integer confirmerRole, Long confirmerUcId) {

        //先删除
        delConsultReservationConfirmRecord(consultReservationInfoId);

        //保存新纪录
        ConsultReservationConfirmRecord confirmRecord = new ConsultReservationConfirmRecord();
        confirmRecord.setConsultReservationInfoId(consultReservationInfoId);
        confirmRecord.setConfirmTime(confirmTime);
        confirmRecord.setSourceConfirmTime(sourceConfirmTime);
        confirmRecord.setConfirmerRole(confirmerRole);
        confirmRecord.setConfirmerUcId(confirmerUcId);
        save(confirmRecord);
        return confirmRecord;
    }

    @Override
    public void delConsultReservationConfirmRecord(Long consultReservationInfoId) {
        update(Wrappers.<ConsultReservationConfirmRecord>lambdaUpdate()
                .set(ConsultReservationConfirmRecord::getDelFlag, DelFlagEnum.YES.getValue())
                .set(ConsultReservationConfirmRecord::getChangedAt, LocalDateTime.now())
                .eq(ConsultReservationConfirmRecord::getConsultReservationInfoId, consultReservationInfoId)
                .eq(ConsultReservationConfirmRecord::getDelFlag, DelFlagEnum.NO.getValue()));
    }
}
