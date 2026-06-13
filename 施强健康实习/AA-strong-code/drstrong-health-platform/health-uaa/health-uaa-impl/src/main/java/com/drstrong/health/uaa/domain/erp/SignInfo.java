package com.drstrong.health.uaa.domain.erp;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

/**
 * ERP登录返回对象
 */
@Data
public class SignInfo implements Serializable {
    @JSONField(name = "USER_ID")
    private String userId;

    @JSONField(name = "TRUE_NAME")
    private String trueName;

    @JSONField(name = "STAFF_SN")
    private String staffSn;

    @JSONField(name = "COMPANY_ID")
    private Integer companyId;

    @JSONField(name = "COMPANY_NAME")
    private String companyName;

    @JSONField(name = "JOB_ID")
    private Integer jobId;

    @JSONField(name = "JOB_NAME")
    private String jobName;

    @JSONField(name = "DPT_ID")
    private Integer deptId;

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
