package com.drstrong.health.common.dto.cure;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 电话问诊回调业务处理DTO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:40 2025/11/12
 * @description ：电话问诊回调业务处理DTO
 */
@Data
@Accessors(chain = true)
public class PhoneConsultCallBackDTO {

    /**
     * 问诊单id
     */
    private Long cureConsultId;

    /**
     * 通话记录id
     */
    private Long cdrId;

    /**
     * 通话时长
     */
    private Integer callDuration;
}
