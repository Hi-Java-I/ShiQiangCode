package com.drstrong.health.im.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 消息模板
 *
 * @author xushaohua
 * @date 2021-8-24
 */
@Data
@Accessors(chain = true)
public class MsgTemplateDTO {

    /**
     * 模板id
     */
    @ApiModelProperty(value = "模板id",required = true)
    private Long templateId;

    /**
     * 模板内容
     */
    @ApiModelProperty(value = "模板内容",required = true)
    private String content;

    /**
     * 当前第几页
     */
    @ApiModelProperty(value = "当前第几页",required = true)
    private Integer page;

    /**
     * 每页条数
     */
    @ApiModelProperty(value = "每页条数",required = true)
    private Integer pageSize;
}
