package com.naiterui.ehp.bs.doctor.vo.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/2/16 14:48
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class RecordWorkContractVO {

    private Long id;

    /**
     * 文件相对路径
     */
    @ApiModelProperty(value = "文件相对路径")
    private String url;

}
