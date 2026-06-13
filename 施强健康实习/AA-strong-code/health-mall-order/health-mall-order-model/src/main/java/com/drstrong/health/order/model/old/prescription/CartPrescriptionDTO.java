package com.drstrong.health.order.model.old.prescription;

import com.drstrong.health.common.vo.prescription.MallPrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.DoctorTeamPolicyInfoResponse;
import com.drstrong.health.order.model.vo.VirtualGoodsInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Description: 同一店铺处方信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartPrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 2391119315906067969L;

    @Deprecated
    private List<MallPrescriptionDTO> mallPrescriptionDTOList;

    @Deprecated
    private List<MallPrescriptionInfoVO> mallPrescriptionInfoVOList;

    /**
     * 订单结算包含的所有治疗方案详情信息 【治疗方案维度】
     */
    private List<TreatmentPlanInfoVO> treatmentPlanInfoVOList;

    private Long storeId;

    private Integer agencyId;

    /**
     * 中西药处方需要分组,用于后面的购物车清除以及处方购买状态的修改
     */
    private Map<Integer, Set<Long>> prescriptionInfo;

    private Map<Long, Long> businessIdAndCartIdMap;

    /**
     * 虚拟商品
     */
    private List<VirtualGoodsInfo> virtualGoodsInfoList;

    private Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> doctorTeamolicyInfos;

    @ApiModelProperty("协定方政策信息")
    private Map<Long, CommonPolicyInfoResponse> agreementPolicyMap;
}
