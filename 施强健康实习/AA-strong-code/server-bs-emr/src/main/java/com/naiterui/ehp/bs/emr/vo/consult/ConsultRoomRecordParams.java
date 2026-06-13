package com.naiterui.ehp.bs.emr.vo.consult;

import java.io.Serializable;

import javax.validation.constraints.NotEmpty;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.hibernate.validator.constraints.Length;

import com.naiterui.ehp.bs.emr.utils.StringUtil;
import com.naiterui.ehp.bp.utils.biz.NameUtils;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * cms 更新病历请求参数
 *
 * @author wangzehao
 */
@SuppressWarnings("WeakerAccess")
@ApiModel(value = "ConsultRoomRecordParams", description = "病历传参对象")
public class ConsultRoomRecordParams implements Serializable {
    private static final long serialVersionUID = -1457267666246307630L;

    /**
     * 病历id
     */
    @NotEmpty(message = "病历ID不能为null")
    @ApiModelProperty(value = "病历id")
    private String recordId;

    /**
     * 咨询主题
     */
    @ApiModelProperty(value = "咨询主题")
    private String consultTheme;

    /**
     * 病情主诉
     */
    @ApiModelProperty(value = "病情主诉")
    @Length(max = 200, message = "病情主诉长度不能超过200")
    private String mainComplaint;

    /**
     * 药物过敏史
     */
    @ApiModelProperty(value = "药物过敏史 ")
    @Length(max = 200, message = "药物过敏史长度不能超过200")
    private String medicAllergys;

    /**
     * 既往病史
     */
    @ApiModelProperty(value = "既往病史")
    @Length(max = 100, message = "既往病史长度不能超过100")
    private String pastHistory;

    /**
     * 是否初复诊  0:初诊 1:复诊
     */
    @ApiModelProperty(value = "是否初复诊  0:初诊 1:复诊")
    private Integer firstDiagnosis;

    /**
     * 疾病处理情况
     */
    @Length(max = 200, message = "疾病处理情况不能超过200")
    @ApiModelProperty(value = "疾病处理情况")
    private String diseaseManagement;

    /**
     * 症状时长
     */
    @Length(max = 100, message = "症状时长长度最大100")
    @ApiModelProperty(value = "症状时长")
    private String symptomsOfTime;

    /**
     * 其他不适
     */
    @Length(max = 200, message = "其他不适不能超过200")
    @ApiModelProperty(value = "其他不适")
    private String otherUnwell;

    /**
     * 判断用户有没有填写数据
     *
     * @return
     */
    public boolean validationUserDate() {
        return StringUtils.isAllEmpty(this.getMedicAllergys(), this.getPastHistory(), this.getDiseaseManagement(),
                this.getSymptomsOfTime(), this.getOtherUnwell()) && this.getFirstDiagnosis() == null;
    }

    /**
     * 删除特殊字符
     */
    public void removeSpecialCharacters() {
        if (StringUtils.isNotEmpty(this.medicAllergys)) {
            this.medicAllergys = NameUtils.handleUtf8mb4(StringUtil.handleString(this.medicAllergys), "");
        }
        if (StringUtils.isNotEmpty(this.pastHistory)) {
            this.pastHistory = NameUtils.handleUtf8mb4(StringUtil.handleString(this.pastHistory), "");
        }
        if (StringUtils.isNotEmpty(this.symptomsOfTime)) {
            this.symptomsOfTime = NameUtils.handleUtf8mb4(StringUtil.handleString(this.symptomsOfTime), "");
        }
        if (StringUtils.isNotEmpty(this.consultTheme)) {
            this.consultTheme = NameUtils.handleUtf8mb4(StringUtil.handleString(this.consultTheme), "");
        }
        if (StringUtils.isNotEmpty(this.mainComplaint)) {
            this.mainComplaint = NameUtils.handleUtf8mb4(StringUtil.handleString(this.mainComplaint), "");
        }
    }

    public String getRecordId() {
        return this.recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getConsultTheme() {
        return this.consultTheme;
    }

    public void setConsultTheme(String consultTheme) {
        this.consultTheme = consultTheme;
    }

    public String getMainComplaint() {
        return this.mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = mainComplaint;
    }

    public String getMedicAllergys() {
        return this.medicAllergys;
    }

    public void setMedicAllergys(String medicAllergys) {
        this.medicAllergys = medicAllergys;
    }

    public String getPastHistory() {
        return this.pastHistory;
    }

    public void setPastHistory(String pastHistory) {
        this.pastHistory = pastHistory;
    }

    public Integer getFirstDiagnosis() {
        return this.firstDiagnosis;
    }

    public void setFirstDiagnosis(Integer firstDiagnosis) {
        this.firstDiagnosis = firstDiagnosis;
    }

    public String getDiseaseManagement() {
        return this.diseaseManagement;
    }

    public void setDiseaseManagement(String diseaseManagement) {
        this.diseaseManagement = diseaseManagement;
    }

    public String getOtherUnwell() {
        return this.otherUnwell;
    }

    public void setOtherUnwell(String otherUnwell) {
        this.otherUnwell = otherUnwell;
    }

    public String getSymptomsOfTime() {
        return this.symptomsOfTime;
    }

    public void setSymptomsOfTime(String symptomsOfTime) {
        this.symptomsOfTime = symptomsOfTime;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
