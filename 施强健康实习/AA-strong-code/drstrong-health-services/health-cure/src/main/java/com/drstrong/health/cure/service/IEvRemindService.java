package com.drstrong.health.cure.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.remind.RemindDTO;
import com.drstrong.health.cure.entity.ev.EvRemind;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 提醒记录 服务类
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
public interface IEvRemindService extends IService<EvRemind> {

    CommonResponse<Void> addConsultRemind(RemindDTO remindDTO);

    /**
     * 收入提醒(模式二新增)
     *
     * @param remindDTOS
     * @return
     */
    CommonResponse<Boolean> addIncomeRemind(List<RemindDTO> remindDTOS);

    /**
     * 获取收益提醒
     *
     * @param ucDoctorId
     * @return
     */
    CommonResponse<Integer> getIncomeRemind(Long ucDoctorId);

}
