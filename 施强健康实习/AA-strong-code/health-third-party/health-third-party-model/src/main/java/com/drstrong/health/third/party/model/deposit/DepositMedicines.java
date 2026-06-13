package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositMedicines implements Serializable {
    private static final long serialVersionUID = -4152393196641054526L;
    /** 药品编号[必填] */
    private String medicine_id;
    /** 数量[必填] */
    private String count;

    /**
     * 药品单价
     */
    private String item_price;

    /**
     * 药品总金额
     */
    private String item_sumamt;

}
