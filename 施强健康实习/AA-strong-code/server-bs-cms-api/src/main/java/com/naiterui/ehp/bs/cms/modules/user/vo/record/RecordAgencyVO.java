package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/7/29
 * @Description: 医生备案医院
 */
@Data
public class RecordAgencyVO {
    /**
     * 互联网医院Id
     */
    private Integer agencyId;
    /**
     * 互联网医院地址
     */
    private String agencyName;
}