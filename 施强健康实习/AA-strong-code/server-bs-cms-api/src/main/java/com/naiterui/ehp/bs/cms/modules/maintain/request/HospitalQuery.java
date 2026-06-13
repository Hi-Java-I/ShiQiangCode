package com.naiterui.ehp.bs.cms.modules.maintain.request;

import com.drstrong.health.common.model.PageRequestDTO;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/7 11:43
 */
@Data
public class HospitalQuery extends PageRequestDTO {
    private String name;
}
