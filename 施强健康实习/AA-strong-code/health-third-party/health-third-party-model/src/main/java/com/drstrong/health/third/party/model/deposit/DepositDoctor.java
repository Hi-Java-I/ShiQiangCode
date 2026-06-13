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
public class DepositDoctor implements Serializable {
    private static final long serialVersionUID = -1037735706991322820L;
    /** 医生编码[必填] */
    private String id;
    /** 医生姓名[必填] */
    private String name;

}
