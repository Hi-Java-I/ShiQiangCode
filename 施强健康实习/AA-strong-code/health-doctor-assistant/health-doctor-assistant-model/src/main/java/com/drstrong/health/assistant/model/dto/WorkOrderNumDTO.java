package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderNumDTO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private Long ucAssistantId;

    private Integer num;

}
