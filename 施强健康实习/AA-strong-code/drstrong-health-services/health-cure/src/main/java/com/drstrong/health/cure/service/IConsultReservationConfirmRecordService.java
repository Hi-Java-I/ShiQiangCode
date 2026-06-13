package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.ConsultReservationConfirmRecord;
import com.drstrong.health.cure.entity.ConsultReservationInfo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 咨询预约信息确认记录表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-12
 */
public interface IConsultReservationConfirmRecordService extends IService<ConsultReservationConfirmRecord> {

    /**
     * 保存预约时间确认记录
     *
     * @param consultReservationInfoId
     * @param sourceConfirmTime
     * @param confirmTime
     * @param confirmerRole
     * @param confirmerUcId
     * @return
     */
    ConsultReservationConfirmRecord saveConfirmRecord(Long consultReservationInfoId, LocalDateTime sourceConfirmTime, LocalDateTime confirmTime, Integer confirmerRole, Long confirmerUcId);

    /**
     * 删除确认记录
     *
     * @param consultReservationInfoId
     */
    void delConsultReservationConfirmRecord(Long consultReservationInfoId);

}
