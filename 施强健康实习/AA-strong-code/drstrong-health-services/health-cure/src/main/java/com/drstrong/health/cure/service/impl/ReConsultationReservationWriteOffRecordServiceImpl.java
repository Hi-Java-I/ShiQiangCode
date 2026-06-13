package com.drstrong.health.cure.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.response.cure.ReConsultWriteOffRecordResponse;
import com.drstrong.health.cure.entity.Patient;
import com.drstrong.health.cure.entity.ReConsultationReservationWriteOffRecord;
import com.drstrong.health.cure.mapper.PatientMapper;
import com.drstrong.health.cure.mapper.ReConsultationReservationWriteOffRecordMapper;
import com.drstrong.health.cure.service.IReConsultationReservationWriteOffRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 复诊核销记录service 实现
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:03 2024/9/5
 * @Description： 复诊核销记录service实现
 * @Modified By：
 */
@Service
public class ReConsultationReservationWriteOffRecordServiceImpl extends ServiceImpl<ReConsultationReservationWriteOffRecordMapper, ReConsultationReservationWriteOffRecord> implements IReConsultationReservationWriteOffRecordService {

    @Resource
    private ReConsultationReservationWriteOffRecordMapper reConsultationReservationWriteOffRecordMapper;


    @Override
    public List<ReConsultWriteOffRecordResponse> getReConsultWriteOffRecordByWorkOrderId(Long workOrderId) {
        List<ReConsultationReservationWriteOffRecord> reConsultationReservationWriteOffRecords = reConsultationReservationWriteOffRecordMapper.selectList(Wrappers.lambdaQuery(ReConsultationReservationWriteOffRecord.class)
                .eq(ReConsultationReservationWriteOffRecord::getWorkOrderId, workOrderId));
        return BeanUtil.copyToList(reConsultationReservationWriteOffRecords, ReConsultWriteOffRecordResponse.class);
    }
}
