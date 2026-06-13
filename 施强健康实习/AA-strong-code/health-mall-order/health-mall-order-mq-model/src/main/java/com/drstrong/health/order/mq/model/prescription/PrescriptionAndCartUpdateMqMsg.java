package com.drstrong.health.order.mq.model.prescription;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * 处方添加购物车消息
 *
 * @Author zkp
 * @Date 2022/8/20 12:41
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionAndCartUpdateMqMsg extends BaseMessage {

    private static final long serialVersionUID = 5862281292003851050L;


    /**
     * key:类型（西药、中药、辅助方）  value 处方、辅助方id
     */
    private PrescriptionInfo prescriptionInfo;

    /**
     *@see com.drstrong.health.order.constants.constant.PrescriptionOperateConstant
     *
     * 0-取消 1-购买 2-下单
     */
    private Integer operateType;



    @Data
    public static class PrescriptionInfo implements Serializable{
        private static final long serialVersionUID = 1132335230417480477L;

        /**
         * 处方类型
         * @see com.drstrong.health.order.constants.enums.PrescriptionTypeEnum
         */
        private Integer type;

        /**
         * 处方id
         */
        private Set<Long> prescriptionIds;
    }
}
