package com.naiterui.ehp.bs.cms.modules.user.request;

import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/26
 */
@Data
public class RecordRequest {

    private RecordInfoBO recordInfoVO;

    private RecordInfoBO oldRecordInfoVO;

    private AuditRecordRequest auditRecord;
}
