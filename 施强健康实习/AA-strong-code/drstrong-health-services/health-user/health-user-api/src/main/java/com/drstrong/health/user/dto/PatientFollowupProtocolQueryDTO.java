package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PatientFollowupQueryDTO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
@Accessors(chain = true)
public class PatientFollowupProtocolQueryDTO implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;

    /**
     * 患者Id
     */
    @ApiModelProperty(value = "患者Id")
    private Long ucPatientId;
    /**
     * 量表id
     */
    @ApiModelProperty("量表id")
    private Long scaleId;
    /**
     * 量表接收人AccountTypeEnum 1 患者  2 医生
     */
    @ApiModelProperty(value = "量表接收人AccountTypeEnum 1 患者  2 医生")
    private Integer fillInType;
}

