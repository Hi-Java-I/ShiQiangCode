package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

/**
 * 开放api接口调用量统计
 *
 * @author guoyongxiang
 * @date 2018/11/22 15:41
 * @since 1.0.0
 */
@Table(name = "api_request_report")
@Entity
public class ApiRequestReport {

    /**
     * 主键
     */
    private Long id;
    /**
     * 应用ID
     * 1:医生服务 {@link com.naiterui.ehp.bp.constants.OpenApiAppEnum#DOCTOR}
     */
    private Integer appId;
    /**
     * API id
     * 百度云-OCR身份证 {@link com.naiterui.ehp.bp.constants.OpenApiEnum#BAIDU_OCR_IDCARD}
     */
    private String apiId;
    /**
     * 成功计次
     */
    private Integer successCount;
    /**
     * 失败计次(请求成功，处理失败)
     */
    private Integer errorCount;
    /**
     * 统计数据日期(yyyy-MM-dd)
     */
    private String date;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 乐观锁
     */
    private Integer version;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "app_id")
    public Integer getAppId() {
        return this.appId;
    }

    public void setAppId(Integer appId) {
        this.appId = appId;
    }

    @Column(name = "api_id")
    public String getApiId() {
        return this.apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    @Column(name = "success_count")
    public Integer getSuccessCount() {
        return this.successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    @Column(name = "error_count")
    public Integer getErrorCount() {
        return this.errorCount;
    }

    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    @Column(name = "date")
    public String getDate() {
        return this.date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Column(name = "created_at")
    public Date getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "changed_at")
    public Date getChangedAt() {
        return this.changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Version
    public Integer getVersion() {
        return this.version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
