package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

@Data
public class ZbMedicineInventory implements Serializable {

    private static final long serialVersionUID = 3836415494859231958L;

    /** 门店编号 */
    private Integer store_id;

    /** 药品编号 */
    private String medicine_id;

    /** 库存量 */
    private Integer count;



}
