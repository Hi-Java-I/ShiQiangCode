package com.drstrong.health.cure.response;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class ReserveActionRecordResponse {

    public static final int CONSULT = 1;
    public static final int XUFANG = 4;
    public static final int PATIENT_DISEASE = 2;
    public static final int RECOM = 3;
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 复诊行为类型：1-发起问诊，2-门诊病历，3-开具处方，4-续方
     */
    private Integer businessType;

    /**
     * 是否开方
     */
    @JsonIgnore
    private Integer isHaveRecom = YesNoEnum.NO.getValue();

    /**
     * 是否绑定扫码
     */
    @JsonIgnore
    private Integer isBindingScan = YesNoEnum.NO.getValue();

    /**
     * 复诊行为业务id：处方id，门诊病历id
     */
    private String businessId;

    /**
     * 复诊行为类型：1-发起问诊，2-门诊病历，3-开具处方，4-续方
     * 1-扫码，2-问诊，3-补充诊疗记录，4-续方
     */
    private Integer completeCureActionType;

    /**
     * 复诊行为id
     */
    private String completeCureActionId;

    /**
     * 有效扫码-判定行为类型：2-门诊病历，3-开具处方
     */
    private Integer scanCureActionType;

    /**
     * 有效扫码-判定行为id
     */
    private String scanCureActionId;

    /**
     * 行为主体角色
     */
    @JsonIgnore
    private Integer accountType;

    /**
     * 处方类型
     */
    @JsonIgnore
    private Integer recomType;

    /**
     * 行为主体姓名
     */
    @JsonIgnore
    private String accountName;

    /**
     * 复诊行为发生时间
     */
    @JsonIgnore
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actReserveTime;

    /**
     * 前端展示内容复诊记录
     */
    private String reserveActionRecord;

    public void buildReserveActionRecord() {
        this.reserveActionRecord = DateUtil.format(this.actReserveTime, DATE_FORMAT) + buildBusinessTypeStr(this.businessType);
    }

    private String buildBusinessTypeStr(int businessType) {
        switch (businessType) {
            case CONSULT: return " 发起线上问诊";
            case PATIENT_DISEASE: return " " + AccountTypeEnum.getDescriptionByValue(this.accountType) + "上传门诊病历";
            case RECOM: return " 开具" + (this.recomType == 1 ? "西药" : "中药") + "处方";
            default: return " 发生复诊行为";
        }
    }

    // 2024-06-19 全病程1.1后展示如下内容
    public void buildReserveActionRecordV2() {
        this.reserveActionRecord = DateUtil.format(this.actReserveTime, DATE_FORMAT) + buildBusinessTypeStrV2(this.businessType);
    }

    private String buildBusinessTypeStrV2(int businessType) {
        switch (businessType) {
            case CONSULT: return " " + AccountTypeEnum.getDescriptionByValue(this.accountType) + this.accountName + "发起问诊-" + buildIsSendRecom(this.isHaveRecom) + buildIsBindingScan(this.isBindingScan);
            case XUFANG: return " " + AccountTypeEnum.getDescriptionByValue(this.accountType) + this.accountName + "发起续方-" + buildIsSendRecom(this.isHaveRecom) + buildIsBindingScan(this.isBindingScan);
            case PATIENT_DISEASE: return " " + AccountTypeEnum.getDescriptionByValue(this.accountType) + this.accountName + "补充诊疗记录" + buildIsBindingScan(this.isBindingScan);
            default: return "";
        }
    }

    private String buildIsSendRecom(int isHaveRecom) {
        return YesNoEnum.isYes(isHaveRecom) ? "已开方" : "未开方";
    }

    private String buildIsBindingScan(int isBindingScan) {
        return YesNoEnum.isYes(isBindingScan) ? "，已绑定扫码" : "";
    }

}
