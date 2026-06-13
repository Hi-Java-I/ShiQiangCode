package com.drstrong.health.common.request.combination;

import com.drstrong.health.common.model.PageRequestDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CombinationPrescriptionListReq extends PageRequestDTO {

    /**
     * 搜索关键字
     */
    private String key;


}
