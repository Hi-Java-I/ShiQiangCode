package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/6
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorInfoRequest {

    private DoctorBaseInfoVO doctorBaseInfoVO;

    private DoctorBaseInfoVO oldDoctorBaseInfoVO;

    private AuditRecordRequest auditRecord;
}
