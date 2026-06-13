package com.drstrong.health.assistant.model.response;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/10/9 11:10
 */
@Data
public class SmsTemplateContentVo {

    /**
     * 自增主键
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String name;

    /**
     * 父id
     */
    @ApiModelProperty(value = "父id")
    private Long parentId;

    /**
     * 排序字段
     */
    @ApiModelProperty(value = "排序字段")
    private Integer orderBy;

    /**
     * 类型 1:患者 2:医生
     */
    @ApiModelProperty(value = "类型 1:患者 2:医生")
    private Integer type;

    /**
     * 短信模板ID
     */
    @ApiModelProperty(value = "短信模板ID")
    private String templateId;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

    /**
     * 内容值
     */
    @ApiModelProperty(value = "内容值")
    private List<JSONObject> value;

    /**
     * 组件类型
     */
    @ApiModelProperty(value = "组件类型")
    private String componentType;

}
