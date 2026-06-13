package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

@Data
@JsonIgnoreProperties
public class RecordWorkContractBO implements java.io.Serializable {


    private static final long serialVersionUID = -8436826147435000690L;
    private Long id;

    /**
     * 文件相对路径
     */
    @ApiModelProperty(value = "文件相对路径")
    private String url;

}
