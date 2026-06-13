package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

@Data
@JsonIgnoreProperties
public class RecordWorkInfoBO implements java.io.Serializable {

    private static final long serialVersionUID = -2986502970326249246L;
    private Long id;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始日期")
    private Date startDate;

    /**
     * 结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "结束日期")
    private Date endDate;

    /**
     * 单位名称
     */
    @ApiModelProperty(value = "单位名称")
    private String employer;

    /**
     * 技术职务
     */
    @ApiModelProperty(value = "技术职务")
    private String title;

    /**
     * 证明人
     */
    @ApiModelProperty(value = "证明人")
    private String certifier;

}
