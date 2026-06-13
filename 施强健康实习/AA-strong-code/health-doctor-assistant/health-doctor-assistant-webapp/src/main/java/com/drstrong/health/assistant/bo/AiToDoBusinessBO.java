package com.drstrong.health.assistant.bo;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class AiToDoBusinessBO {
    /**
     * 待办id
     */
    private Long workOrderId;

    /**
     * erpId
     */
    private String erpId;

}
