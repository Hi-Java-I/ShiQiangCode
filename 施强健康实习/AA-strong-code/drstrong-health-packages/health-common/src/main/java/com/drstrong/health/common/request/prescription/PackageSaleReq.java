package com.drstrong.health.common.request.prescription;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description PackageSaleReq
 * @since 2024/8/10
 */
@Data
public class PackageSaleReq implements Serializable {

    private static final long serialVersionUID = -1L;

    private List<String> packageCodeList;
}
