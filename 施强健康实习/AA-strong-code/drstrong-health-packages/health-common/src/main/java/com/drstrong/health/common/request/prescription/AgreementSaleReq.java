package com.drstrong.health.common.request.prescription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description AgreementSaleReq
 * @since 2024/7/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgreementSaleReq implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<String> prescriptionSnList;
}
