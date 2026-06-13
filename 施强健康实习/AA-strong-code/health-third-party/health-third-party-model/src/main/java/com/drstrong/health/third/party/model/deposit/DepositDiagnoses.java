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
public class DepositDiagnoses implements Serializable {

    private static final long serialVersionUID = -3489657947799870199L;
    /** 诊断编码[必填] */
    private String id;
    /** 诊断名称[必填] */
    private String name;

}
