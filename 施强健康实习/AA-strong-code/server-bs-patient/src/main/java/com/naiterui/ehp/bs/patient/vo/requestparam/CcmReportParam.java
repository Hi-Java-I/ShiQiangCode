package com.naiterui.ehp.bs.patient.vo.requestparam;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 肠常美合作检测报告参数
 *
 * @author zhoupeipei
 * @date 2019/4/9 下午1:22
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CcmReportParam implements Serializable {
    private static final long serialVersionUID = -1406780623700797080L;
    /**
     * 推荐id
     */
    private Long recomId;
    /**
     * 报告地址
     */
    private String reportUrl;
    /**
     * 报告编号
     */
    private String reportSN;

    /**
     * 报告详情id
     */
    private Long reportId;

    public Long getReportId() {
        return this.reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public String getReportSN() {
        return this.reportSN;
    }

    public void setReportSN(String reportSN) {
        this.reportSN = reportSN;
    }

    public Long getRecomId() {
        return this.recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public String getReportUrl() {
        return this.reportUrl;
    }

    public void setReportUrl(String reportUrl) {
        this.reportUrl = reportUrl;
    }

    public boolean validate() {
        if (null == this.recomId || StringUtils.isBlank(this.reportUrl) || StringUtils.isBlank(this.reportSN)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
