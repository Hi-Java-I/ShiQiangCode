package com.naiterui.ehp.bs.emr.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 病历模板对象
 *
 * @author yingsu
 * @date 2018/11/14 11:23
 * @since 1.0.0
 */
@ApiModel(value = "RecordTemplateVO", description = "病历模板对象")
public class RecordTemplateVO implements Serializable {
    private static final long serialVersionUID = 8881474928380724729L;

    @ApiModelProperty(value = "病历模板类型(1：通用模板，2：肝病模板，3：量表模板)")
    private Integer type;

    @ApiModelProperty(value = "模板id")
    private Long id;

    @ApiModelProperty(value = "模板名称")
    private String name;

    @ApiModelProperty(value = "机构")
    private String institutions;

    public RecordTemplateVO() {
    }

    public RecordTemplateVO(Long id, Integer type, String name, String institutions) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.institutions = institutions;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    public String getInstitutions() {
        return institutions;
    }

    public void setInstitutions(String institutions) {
        this.institutions = institutions;
    }
}
