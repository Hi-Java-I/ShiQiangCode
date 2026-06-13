package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医生证件资质信息
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "LicenceVO", description = "医生证件资质信息 vo")
public class LicenceVO implements java.io.Serializable {

    private static final long serialVersionUID = 1812520155348742711L;

    @JsonIgnore
    private Long id;

    /**
     * 医生ID
     */
    @JsonIgnore
    @ApiModelProperty(hidden = true)
    private Long doctorId;

    /**
     * 资质类型1:个人照片,2:工作证,3:职业资格证,4:身份证,5:职称证书,6:医师资格证
     */
    @JsonIgnore
    @ApiModelProperty(hidden = true)
    private Integer type;

    @ApiModelProperty(hidden = true)
    private String number;


    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer idType;

    /**
     * 图片地址有序集合：<code>urls</code>
     */
    @ApiModelProperty(value = "图片地址有序集合")
    private List<String> urls;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public List<String> getUrls() {
        return urls;
    }

    public void setUrls(List<String> urls) {
        this.urls = urls;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    @Override
    public String toString() {
        return "LicenceVO{" + "id=" + id + ", doctorId=" + doctorId + ", type=" + type + ", urls=" + urls + '}';
    }
}
