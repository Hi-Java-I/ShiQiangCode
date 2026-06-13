package com.drstrong.health.common.dto.prescription;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liping
 * @since 2023/7/3
 */
@Data
public class MedicationDealDTO implements Serializable {

    private static final long serialVersionUID = -5413286442425396220L;

    private Integer recomType;

    private String serialNumber;

    private Long recomId;

    private Long doctorId;

    private Long patientId;

    private Date dealDate;

    private String businessId;

    public void buildBusinessId() {
        this.businessId = doctorId + "-" + patientId;
    }

}
