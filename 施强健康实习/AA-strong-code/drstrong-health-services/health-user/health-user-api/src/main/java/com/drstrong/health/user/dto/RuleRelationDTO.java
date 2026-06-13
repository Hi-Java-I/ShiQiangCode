package com.drstrong.health.user.dto;


import lombok.Data;

/**
 *
 */
@Data
public class RuleRelationDTO {


    /**
     * 源ID
     */
    private int sourceId;

    /**
     * 目标ID
     */
    private int targetId;

    /**
     * 关系类型 1 且 2或
     */
    private int relation;


}
