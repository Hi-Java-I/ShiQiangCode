package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * PatientFollowupPhaseRequest
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
public class PatientFollowupPhaseRequest implements Serializable {

    private static final long serialVersionUID = 219732814949644861L;

    /**
     * 量表填写记录id
     */
    @ApiModelProperty(value = "量表填写记录id")
    private Long scaleRecordId;

    /**
     * 量表填写内容
     */
    @ApiModelProperty(value = "量表填写内容")
    private String scaleContentDetail;




}

