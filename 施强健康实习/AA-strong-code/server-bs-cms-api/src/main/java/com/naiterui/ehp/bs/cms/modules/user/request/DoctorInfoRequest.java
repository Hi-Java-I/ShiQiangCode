package com.naiterui.ehp.bs.cms.modules.user.request;

import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorBaseInfoVO;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/6
 */
@Data
public class DoctorInfoRequest {

    private DoctorBaseInfoVO doctorAuthDetailsVO;

    private AuditRecordRequest auditRecord;
}
