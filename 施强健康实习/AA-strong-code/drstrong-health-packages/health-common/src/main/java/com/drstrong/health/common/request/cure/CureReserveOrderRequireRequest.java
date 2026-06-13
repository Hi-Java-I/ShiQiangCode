package com.drstrong.health.common.request.cure;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName CureReserveOrderRequireRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/20 15:51
 */
@Data
public class CureReserveOrderRequireRequest implements Serializable {
    private static final long serialVersionUID = 202411201551523523L;

    /**
     * 患者ucid
     */
    private Long ucPatientId;

    /**
     * 医生ucid
     */
    private Long ucDoctorId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
