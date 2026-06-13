package com.drstrong.health.user.dto;

import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * ActivityRecordInitRedisDTO
 *
 * @author xck
 * @since 2025-07-16 09:27:24
 */
@Data
@Accessors(chain = true)
public class ActivityRecordInitRedisDTO implements Serializable {
    private static final long serialVersionUID = 202507161136523523L;

    /**
     * 随访量表数据
     */
    private ActivityRecordResponse recordResponse;
    /**
     * 量表id
     */
    private Long scaleId;
    /**
     *  患者
     */
    private Long patientId;
}

