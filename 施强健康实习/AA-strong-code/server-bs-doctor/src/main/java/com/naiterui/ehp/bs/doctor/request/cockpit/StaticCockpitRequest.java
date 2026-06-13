package com.naiterui.ehp.bs.doctor.request.cockpit;

import lombok.Data;

@Data
public class StaticCockpitRequest {
    /**
     * 平台ID
     */
    private Long paltformId;
    /**
     * 静态配置项
     */
    private StaticCockpit staticCockpit;
}
