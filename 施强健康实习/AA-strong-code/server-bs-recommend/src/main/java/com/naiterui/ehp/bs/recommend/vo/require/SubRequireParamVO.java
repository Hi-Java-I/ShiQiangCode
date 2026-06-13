package com.naiterui.ehp.bs.recommend.vo.require;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 提交购药申请参数vo
 *
 * @ClassName: SubRequireParamVO
 * @author: chengqiang
 * @date: 2018年8月3日 下午1:32:56
 */
@ApiModel(value = "SubRequireParamVO", description = "提交购药申请参数vo")
public class SubRequireParamVO implements Serializable {

    /**
     * @fieldName: serialVersionUID
     * @fieldType: long
     */
    private static final long serialVersionUID = 1901144388208648551L;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 时间戳 用于避免重发
     */
    @ApiModelProperty(value = "当前时间戳", example = "1533632677000")
    private Long timestamp;

    /**
     * 求药ID
     */
    @ApiModelProperty(value = "求药ID[首次提交购药申请时不填，重新提交购药申请时必填]")
    private Long requireId;

    /**
     * 求药明细-改为json传参
     */
    @ApiModelProperty(value = "求药明细json")
    private String itemJson;


    @Override
    public String toString() {
        return "SubRequireParamVO [patientId=" + patientId + ", doctorId=" + doctorId + ", timestamp=" + timestamp
                + ", requireId=" + requireId + ", itemJson=" + itemJson + "]";
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Long getRequireId() {
        return requireId;
    }

    public void setRequireId(Long requireId) {
        this.requireId = requireId;
    }

    public String getItemJson() {
        return itemJson;
    }

    public void setItemJson(String itemJson) {
        this.itemJson = itemJson;
    }

}
