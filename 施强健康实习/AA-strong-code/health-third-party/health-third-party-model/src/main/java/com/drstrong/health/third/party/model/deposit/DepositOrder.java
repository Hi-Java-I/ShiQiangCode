package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositOrder implements Serializable {
    private static final long serialVersionUID = 2924285698717273483L;

    /** 订单编号 */
    private String id;
    /** 患者信息 */
    private DepositPatient patient;
    /** 处方信息 */
    private List<DepositPrescription> prescription;

}
