package com.naiterui.ehp.bs.recommend.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddPreServicePolicyBO {

    /**
     * 联合处方编码
     */
    private String parentInstanceSn;

    /**
     * 服务包编码
     */
    private String servicePackageCode;

    /**
     * 服务包费用(元)
     */
    private BigDecimal servicePackageFee;

    /**
     * 自设费用(元)
     */
    private BigDecimal doctorSelfSetFee;

    /**
     * 新老版本兼容
     */
    private Integer version;

    /**
     * 当前登录用户角色
     */
    private Integer currentRoleId;
}
