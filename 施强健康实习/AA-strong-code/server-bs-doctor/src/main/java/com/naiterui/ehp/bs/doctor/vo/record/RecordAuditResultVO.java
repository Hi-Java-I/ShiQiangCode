package com.naiterui.ehp.bs.doctor.vo.record;

import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/2/24 13:43
 * @since 1.0.0
 */
@Data
public class RecordAuditResultVO {

    /**
     * 备案状态-通过 {@value}
     */
    public static final String RECORD_FLAG_PASS = "3";

    /**
     * 备案状态-不通过 {@value}
     */
    public static final String RECORD_FLAG_FAILED = "4";

    /**
     * 备案状态-挂起 {@value}
     */
    public static final String RECORD_FLAG_HANG = "6";

    private String in_doc_code;
    private String record_flag;

}
