package com.naiterui.ehp.bs.cms.modules.user.vo;

import java.util.List;

import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;

import lombok.Data;

/**
 * <pre>
 *       患者详情
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-05-15 12:57
 * @since 1.0.0
 */
@Data
public class PatientDetailsVO {

    /**
     * 基本资料
     */
    private PatientBaseInfoVO baseInfo;

    /**
     * 关注医生
     */
    private List<DoctorBaseInfoVO> focusOnDoctors;

    /**
     * 咨询记录
     */
    private List<ConsultSessionVO> consultSessionList;

    /**
     * 订单列表
     */
    private List<OrderVO> orderList;

}
