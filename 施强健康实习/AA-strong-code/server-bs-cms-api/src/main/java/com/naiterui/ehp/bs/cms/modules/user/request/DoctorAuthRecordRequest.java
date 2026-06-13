package com.naiterui.ehp.bs.cms.modules.user.request;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/6
 */
@Data
public class DoctorAuthRecordRequest {

    private DoctorBaseInfoRequest doctorBaseInfoVO;

    private DoctorBaseInfoRequest oldDoctorBaseInfoVO;

    private AuditRecordRequest auditRecord;
}
