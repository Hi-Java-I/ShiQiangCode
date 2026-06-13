package com.naiterui.ehp.bs.recommend.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <pre>
 * 物流跟踪信息详情BO
 * </pre>
 *
 * @author gaoliangliang
 * @date 2019/2/22 1:52 PM
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTraceInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = 6058046173841784898L;

    private String opeTitle;

    private String opeRemark;

    private String opeName;

    private String opeTime;

    private String waybillCode;

    private String courier;

    private String courierTel;

}
