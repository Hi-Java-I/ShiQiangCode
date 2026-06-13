package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * huangpeng
 * 2023/6/13 19:51
 */
@Data
public class ZbMedicineInventoryBody implements Serializable {
    private static final long serialVersionUID = 5617311291479576114L;

    /**
     * 错误码：0表示没有记录，1表示还有记录
     */
    private String errorCode;

    private List<ZbMedicineInventory> MedicineInventory;
}

