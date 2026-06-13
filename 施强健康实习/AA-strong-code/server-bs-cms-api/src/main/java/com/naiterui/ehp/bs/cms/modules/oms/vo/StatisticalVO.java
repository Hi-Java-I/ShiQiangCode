package com.naiterui.ehp.bs.cms.modules.oms.vo;

import lombok.Data;

@Data
public class StatisticalVO implements java.io.Serializable {
    private static final long serialVersionUID = -3868848310711881266L;

    private Long productId;

    private String productName;

    private Long skuId;

    private String skuName;

    private Long countNum;

}
