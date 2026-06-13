package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.common.json.UrlNew;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/2/16 14:48
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties
public class RecordWorkContractVO implements java.io.Serializable {

    private static final long serialVersionUID = -6694011528045124903L;

    private Long id;

    /**
     * 文件相对路径
     */
    @UrlNew(config = "file.url.read-prefix.base", code = "1" , type = "config")
    @ApiModelProperty(value = "文件相对路径")
    private String url;

}
