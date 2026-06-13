package com.naiterui.ehp.bs.jinshuju.bean;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

/**
 *
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class JinshujuForm implements Serializable {

    private static final long serialVersionUID = 2726140305344342365L;

    private String id;

    /**
     * 表单唯一标识
     */
    private String form;

    /**
     * 表单名
     */
    private String name;

    /**
     * 表单描述
     */
    private String description;

    /**
     * 表单问题列表
     */
    List<Map<String, JinshujuFormField>> fields;
}
