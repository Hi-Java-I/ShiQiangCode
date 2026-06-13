package com.drstrong.health.assistant.dto;

import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @ClassName NewFollowUpReminderForBdDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/6 14:34
 */
@Data
public class NewFollowUpReminderForBdDTO implements Serializable {
    private static final long serialVersionUID = 202407061434523523L;

    /**
     * ucDoctorId-DoctorVo
     */
    private Map<Long, DoctorVO> ucDoctorIdDoctorVoMap;

    /**
     * doctorId-BsUserInfoVO
     */
    private Map<Long, BsUserInfoVO> ucDoctorIdBdVoMap;

    /**
     * workOrderId-SelectTaskResp
     */
    private Map<String, SelectTaskResp> workIdTaskMap;

}
