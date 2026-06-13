package com.naiterui.ehp.bs.patient.vo.qrcode;

import lombok.Builder;
import lombok.Data;

/**
 * @author: zkp
 * @date: 2021/11/10
 */
@Data
@Builder
public class CodeParamVO {
    private String resource;
    private String doctorId;
}
