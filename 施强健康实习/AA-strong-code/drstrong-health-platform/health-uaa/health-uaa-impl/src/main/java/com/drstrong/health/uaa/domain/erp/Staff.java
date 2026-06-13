package com.drstrong.health.uaa.domain.erp;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;

@Data
public class Staff {
    private String trueName;

    private String staffSn;

    private Integer companyId;

    private String companyName;

    private Integer jobId;

    private String jobName;

    public String getCompanyName() {
        return null != companyName ? companyName : CharSequenceUtil.EMPTY;
    }

    public String getJobName() {
        return null != jobName ? jobName : CharSequenceUtil.EMPTY;
    }

    public String getTrueName() {
        return null != trueName ? trueName : CharSequenceUtil.EMPTY;
    }
}
