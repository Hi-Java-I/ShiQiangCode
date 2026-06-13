/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;

/**
 * 临床诊断
 * @author guoyongxiang
 * @since 2.9.0
 */
public class DiagnosisVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5565804029849959867L;
    /**
     * 诊断标识 0:标准库
     */
    public static final int TYPE_STANDARD = 0;
    /**
     * 诊断标识 1:自定义
     */
    public static final int TYPE_CUSTOM = 1;
    //显示删除线
    public static final int DELETE_LINE_SHOW = 1;
    //不显示删除线
    public static final int DELETE_LINE_NO_SHOW = 2;

    /** 诊断id */
    @ApiModelProperty(value = "诊断id", example = "1")
    private Long id;

    /** 诊断名称 */
    @ApiModelProperty(value = "诊断名称", example = "小儿麻痹症")
    private String name;

    /** 诊断标识 0:标准库, 1:自定义 */
    @ApiModelProperty(value = "诊断标识 0:标准库, 1:自定义", example = "0")
    private Integer type;

    /** ICD10标准诊断码 */
    @ApiModelProperty(value = "ICD10标准诊断码")
    private String code;

    /**
     * 主要编码
     */
    @ApiModelProperty(value = "主要编码")
    private String mainCode;
    /**
     * 附加编码
     */
    @ApiModelProperty(value = "附加编码")
    private String attachCode;

    @ApiModelProperty("全文搜索权重分数")
    private Float score;
    
    @ApiModelProperty("初识权重(常用诊断，设计上限9)")
    private Integer weightCustom;
    
    @ApiModelProperty("自定义权重(设计上限51)")
    private Integer weightDef;

    @ApiModelProperty("诊断别名")
    private String alias;

    @ApiModelProperty(value = "诊断的备注信息", hidden = true)
    private String remark;

    @ApiModelProperty("诊断类型：0-中医诊断，1-西医诊断")
    private Integer diagnosisType;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getMainCode() {
        return mainCode;
    }

    public void setMainCode(String mainCode) {
        this.mainCode = mainCode;
    }

    public String getAttachCode() {
        return attachCode;
    }

    public void setAttachCode(String attachCode) {
        this.attachCode = attachCode;
    }

    /** 是否显示删除线 1:是, 2:不是 */
    @ApiModelProperty(value = "是否显示删除线 1:显示, 2:不显示", example = "0")
    private Integer deleteLineShow;

    public DiagnosisVO() {
        super();
    }

    public DiagnosisVO(Long id, String name, Integer type) {
        super();
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public DiagnosisVO(Long id, String name, Integer type,String remark) {
        super();
        this.id = id;
        this.name = name;
        this.type = type;
        this.remark = remark;
    }

    public DiagnosisVO(Long id, String name, Integer type, String code, Integer deleteLineShow) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.code = code;
        this.deleteLineShow = deleteLineShow;
    }

    public Integer getDeleteLineShow() {
        return deleteLineShow;
    }

    public void setDeleteLineShow(Integer deleteLineShow) {
        this.deleteLineShow = deleteLineShow;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


    public Float getScore() {
		return score;
	}

	public void setScore(Float score) {
		this.score = score;
	}

	public Integer getWeightCustom() {
		return weightCustom;
	}

	public void setWeightCustom(Integer weightCustom) {
		this.weightCustom = weightCustom;
	}

	public Integer getWeightDef() {
		return weightDef;
	}

	public void setWeightDef(Integer weightDef) {
		this.weightDef = weightDef;
	}

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public Integer getDiagnosisType() {
        return diagnosisType;
    }

    public void setDiagnosisType(Integer diagnosisType) {
        this.diagnosisType = diagnosisType;
    }

    @Override
    public String toString() {
        return "DiagnosisVO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", code='" + code + '\'' +
                ", mainCode='" + mainCode + '\'' +
                ", attachCode='" + attachCode + '\'' +
                ", deleteLineShow=" + deleteLineShow +
                '}';
    }
}
