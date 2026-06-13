package com.drstrong.health.cure.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.RemindTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ConsultRemindEventMqMsg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.dto.remind.RemindDTO;
import com.drstrong.health.cure.entity.BsUserInfoEntity;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.ev.EvRemind;
import com.drstrong.health.cure.enums.RemindStatusEnum;
import com.drstrong.health.cure.mapper.EvRemindMapper;
import com.drstrong.health.cure.service.IEvRemindService;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 提醒记录 服务实现类
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@Service
@Slf4j
public class EvRemindServiceImpl extends ServiceImpl<EvRemindMapper, EvRemind> implements IEvRemindService {

    @Value("${health.cure.rocketmq.topic.remind-event}")
    private String remindEventMsgTopic;

    @Value("${health.cure.rocketmq.topic.remind-event-new}")
    private String remindEventMsgTopicNew;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> addConsultRemind(RemindDTO remindDTO) {
        Long userId = UserUtil.getUserId();
        Long doctorId = remindDTO.getDoctorId();
        Long patientId = remindDTO.getPatientId();
        Long sourceId = remindDTO.getSourceId();
        Date remindTime = remindDTO.getRemindTime();
        long between = DateUtil.between(new Date(), remindTime, DateUnit.SECOND, false);
        if ((between <= 0)) {
            return CommonResponse.fail("提醒时间不能小于当前时间");
        }

        ConsultRemindEventMqMsg remindMqMsg = ConsultRemindEventMqMsg.builder()
                .consultId(sourceId)
                .doctorId(doctorId)
                .patientId(patientId)
                .remindTime(remindTime)
                .delaySeconds(between)
                .createBy(userId)
                .remindType(RemindTypeEnum.DA_SET_CONSULT_REMIND.getValue())
                .build();
        mqMessageHandler.sendMsg(remindEventMsgTopicNew, null, remindMqMsg);

        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Boolean> addIncomeRemind(List<RemindDTO> remindDTOS) {
        List<EvRemind> reminds = new ArrayList<>();
        remindDTOS.forEach(r -> {
            EvRemind remind = BeanUtil.toBean(r, EvRemind.class);
            remind.setRemindType(RemindTypeEnum.DOCTOR_INCOME_REMIND.getValue());
            reminds.add(remind);
        });
        boolean result = this.saveBatch(reminds);
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<Integer> getIncomeRemind(Long ucDoctorId) {
        Integer result = 0;
        Wrapper<EvRemind> queryWrapper = Wrappers.<EvRemind>lambdaQuery()
                .eq(EvRemind::getUcDoctorId, ucDoctorId)
                .eq(EvRemind::getRemindType, RemindTypeEnum.DOCTOR_INCOME_REMIND.getValue())
                .eq(EvRemind::getRemindStatus, RemindStatusEnum.TO_BE_REMIND.getValue())
                .eq(EvRemind::getDeleteFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(EvRemind::getId);
        int count = this.count(queryWrapper);
        log.info("医生收益待提醒数量count:{}", count);
        if (count > 0) {
            result = 1;
            updateRemind(ucDoctorId);
        }
        return CommonResponse.success(result);
    }

    private void updateRemind(Long ucDoctorId) {
        log.info("收益提醒更新为已提醒,ucDoctorId", ucDoctorId);
        LambdaUpdateWrapper<EvRemind> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(EvRemind::getUcDoctorId, ucDoctorId)
                .eq(EvRemind::getRemindType, RemindTypeEnum.DOCTOR_INCOME_REMIND.getValue())
                .eq(EvRemind::getRemindStatus, RemindStatusEnum.TO_BE_REMIND.getValue())
                .eq(EvRemind::getDeleteFlag, DelFlagEnum.NO.getValue())
                .set(EvRemind::getRemindStatus, RemindStatusEnum.HAVE_REMINDED.getValue())
                .set(EvRemind::getChangedAt, com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        this.update(updateWrapper);
    }
}
