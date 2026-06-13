package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description AuditPrescriptionReq
 * @since 2024/10/14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditPrescriptionReq implements Serializable {

    private static final long serialVersionUID = -1810811025667086825L;

    private Long recordId;

    private String prescriptionSn;

    private Boolean auditPassFlag;

    private String auditRemark;

}
