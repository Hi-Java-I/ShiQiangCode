package com.naiterui.ehp.bs.emr.vo.offlinecase;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplementMedicalRecordPermissionVO {

    private Integer doctorPermission = 1;

    private Integer patientPermission = 1;

    private Integer assistPermission = 1;

    private Integer doctorAssistantPermission = 1;

    private Integer doctorHelperPermission = 1;

}
