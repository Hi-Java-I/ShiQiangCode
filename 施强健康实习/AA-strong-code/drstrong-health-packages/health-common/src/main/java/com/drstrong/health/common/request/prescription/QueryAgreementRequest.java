package com.drstrong.health.common.request.prescription;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/26 11:13
 */
@Data
public class QueryAgreementRequest implements Serializable {
    private String prescriptionNumber;

    private String zbProductCode;

    private String prescriptionName;

    private List<String> prescriptionSnList;
}
