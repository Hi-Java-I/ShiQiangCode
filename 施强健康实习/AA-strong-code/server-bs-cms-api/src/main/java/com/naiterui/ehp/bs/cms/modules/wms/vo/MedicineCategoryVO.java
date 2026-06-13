package com.naiterui.ehp.bs.cms.modules.wms.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class MedicineCategoryVO implements Serializable {
    private static final long serialVersionUID = 3327212330639794804L;
    private Long productId;
    private String name;
}
