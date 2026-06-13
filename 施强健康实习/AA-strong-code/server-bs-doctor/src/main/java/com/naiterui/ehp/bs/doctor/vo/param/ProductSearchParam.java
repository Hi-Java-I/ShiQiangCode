package com.naiterui.ehp.bs.doctor.vo.param;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.doctor.enums.AggSearchSourceEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 搜索商品参数
 * @author fwd
 */
@ApiModel(value = "ProductSearchParam", description = "搜索商品参数")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSearchParam extends PageParamVO implements Serializable {

    private static final long serialVersionUID = -4607704502933087332L;

    /** 医生ID */
    @ApiModelProperty(value = "医生ID", required = true, dataType = "long")
    private Long doctorId;

    /** 患者ID */
    @ApiModelProperty(value = "患者ID", dataType = "long")
    private Long patientId;
    
    /** 搜索关键字 */
    @ApiModelProperty(value = "搜索关键字", dataType = "String")
    private String key;
    
    @ApiModelProperty(value = "通用名", dataType = "String")
    private String commonName;

    /** 排序字段 */
    @ApiModelProperty(value = "分类ID",dataType = "int")
    private Long categoryId;
    
    @ApiModelProperty(value = "商品类型：1或不传-中西药品,4-健康商品（保健品等）", dataType = "int")
    private Integer productType;

    private String diagnosesJson;

    private List<Integer> diagnoses;

    private boolean isDiagnosticDrugs;

    /**
     * 是否展示套餐信息 默认返回套餐信息
     */
    private Boolean includePackageInfo = true;

    /**
     * {@link AggSearchSourceEnum}
     */
    @ApiModelProperty("搜索来源:0或者不传就是空中药房,1添加药品入口")
    private Integer searchSource;

    @ApiModelProperty("医生用户中心ID（作兼容用）")
    private Long ucDoctorId;

    @ApiModelProperty("当前登录用户角色ID")
    private Integer currentRoleId;

    public Integer getCurrentRoleId() {
        return currentRoleId;
    }

    public void setCurrentRoleId(Integer currentRoleId) {
        this.currentRoleId = currentRoleId;
    }

    public Long getUcDoctorId() {
        return ucDoctorId;
    }

    public void setUcDoctorId(Long ucDoctorId) {
        this.ucDoctorId = ucDoctorId;
    }

    public Integer getSearchSource() {
        return searchSource;
    }

    public void setSearchSource(Integer searchSource) {
        this.searchSource = searchSource;
    }


    public Boolean getIncludePackageInfo() {
        return includePackageInfo;
    }

    public void setIncludePackageInfo(Boolean includePackageInfo) {
        this.includePackageInfo = includePackageInfo;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getCommonName() {
		return commonName;
	}

	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}

	public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

	public Integer getProductType() {
		return productType;
	}

	public void setProductType(Integer productType) {
		this.productType = productType;
	}

    public List<Integer> getDiagnoses() {
        return CharSequenceUtil.isNotEmpty(diagnosesJson) ? JSON.parseArray(diagnosesJson, Integer.class) : diagnoses;
    }

    public String getDiagnosesJson() {
        return diagnosesJson;
    }

    public void setDiagnosesJson(String diagnosesJson) {
        this.diagnosesJson = diagnosesJson;
    }

    public void setDiagnoses(List<Integer> diagnoses) {
        this.diagnoses = diagnoses;
    }

    public boolean getIsDiagnosticDrugs() {
        return isDiagnosticDrugs;
    }

    public void setIsDiagnosticDrugs(boolean diagnosticDrugs) {
        isDiagnosticDrugs = diagnosticDrugs;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
