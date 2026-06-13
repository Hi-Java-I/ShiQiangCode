package com.drstrong.health.im.domain.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 消息模板返回VO
 * @author xushaohua
 */
@ApiModel
@Data
@AllArgsConstructor
public class MsgTemplateVO {
    /**
     * 消息模板id
     */
    @ApiModelProperty(value = "模板id",required = true)
    private Long id;

    /**
     * 模板内容
     */
    @ApiModelProperty(value = "模板内容",required = true)
    private String content;

}
