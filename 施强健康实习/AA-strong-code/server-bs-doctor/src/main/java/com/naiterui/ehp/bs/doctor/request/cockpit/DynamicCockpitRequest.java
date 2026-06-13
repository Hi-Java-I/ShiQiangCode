package com.naiterui.ehp.bs.doctor.request.cockpit;

import lombok.Data;

@Data
public class DynamicCockpitRequest {
    /**
     * 平台ID
     */
    private Long paltformId;
    /**
     * 动态配置项
     */
    private DynamicCockpit dynamicCockpit;
}
