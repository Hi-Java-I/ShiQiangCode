package com.naiterui.ehp.bs.cms.modules.wms.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/6/23 11:33
 * @since 1.0.0
 */
@Builder
@Data
public class SkuUsageVO {


    private SkuInfoVO sku;

    private UsageVO usage;

}
