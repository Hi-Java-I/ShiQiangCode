package com.drstrong.health.order.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 购物车 DO
 *
 * @author liuqiuyi
 * @date 2021/12/21 16:58
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class OrderCartItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long businessId;

    private Integer businessType;

    private Integer byCount;

    private Integer delFlag;
}
