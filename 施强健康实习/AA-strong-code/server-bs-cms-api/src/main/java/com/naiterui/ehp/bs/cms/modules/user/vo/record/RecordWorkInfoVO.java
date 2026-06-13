package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/2/16 14:26
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties
public class RecordWorkInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = -4344364738097809770L;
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
