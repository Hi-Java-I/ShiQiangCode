package com.naiterui.ehp.bs.doctor.vo.record;

import com.naiterui.ehp.bs.doctor.vo.AuditRecordRequest;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/26
 */
@Data
public class RecordRequest {

    private RecordInfoVO recordInfoVO;

    private RecordInfoVO oldRecordInfoVO;

    private AuditRecordRequest auditRecord;
}
