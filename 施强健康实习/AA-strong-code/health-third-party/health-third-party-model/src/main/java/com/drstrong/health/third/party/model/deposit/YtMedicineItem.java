package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description YtMedicineItem
 * @since 2023/9/8
 */
@Data
public class YtMedicineItem implements Serializable {

    private static final long serialVersionUID = 5557659869609640852L;

    private String SourceSerialNumber;

    private String hospitalCode;

    private Double price;

    private Double amount;

    private String itemNo;

    private String code;

    private Double quantity;
}
