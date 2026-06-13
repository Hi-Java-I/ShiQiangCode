package com.drstrong.health.order.model.request.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @Author zkp
 * @Date 2022/8/11 23:30
 **/
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateB2cPrecisionAndCartRequest {


    private Set<Long> cartIds;

    /**
     * @see com.drstrong.health.order.constants.constant.PrescriptionOperateConstant
     */
    private Integer operateType;
}
