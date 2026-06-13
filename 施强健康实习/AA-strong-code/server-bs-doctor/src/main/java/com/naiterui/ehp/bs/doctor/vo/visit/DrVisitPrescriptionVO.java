package com.naiterui.ehp.bs.doctor.vo.visit;

/**
 * 用药随访中的处方单信息

 * @version 2016年11月15日 下午8:02:52
 */
public class DrVisitPrescriptionVO {
    /**
     * 订单中购药类型：1. 推荐购药
     */
    public static final Integer BUY_TYPE_IN_ORDER_RECOM = 1;
    
    /**
     * 订单中购药类型：2. 自主购药
     */
    public static final Integer BUY_TYPE_IN_ORDER_SELF = 2;
    
    private Integer type;               // 购药类型

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
