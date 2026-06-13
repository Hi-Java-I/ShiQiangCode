package com.drstrong.health.assistant.model.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author liping
 * @version 1.0
 * @title OtherWorkOrderVO
 * @description
 * @create 2023/11/15
 */
@Data
public class OtherWorkOrderVO extends ListWorkOrderVO implements Serializable {

    private String dealName;

}
