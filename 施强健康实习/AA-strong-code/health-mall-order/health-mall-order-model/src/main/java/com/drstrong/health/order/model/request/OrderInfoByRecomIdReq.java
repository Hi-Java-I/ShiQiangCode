package com.drstrong.health.order.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author huangpeng
 * @description OrderInfoByRecomIdReq
 * @since 2025/2/24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderInfoByRecomIdReq implements Serializable {

    private Set<Long> recomIds;

    private Integer bussinessType;
}
