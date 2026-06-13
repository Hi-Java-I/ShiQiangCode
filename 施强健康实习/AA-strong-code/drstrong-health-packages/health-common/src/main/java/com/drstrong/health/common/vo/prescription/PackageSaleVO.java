package com.drstrong.health.common.vo.prescription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description PackageSaleVO
 * @since 2024/8/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PackageSaleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String packageCode;

    private Integer sevenDaySales;
}