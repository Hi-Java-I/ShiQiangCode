package com.naiterui.ehp.bs.recommend.controller.inner;


import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bs.recommend.controller.request.SimpleIdRequest;
import com.naiterui.ehp.bs.recommend.controller.response.SimpleDrugRemindResponse;
import com.naiterui.ehp.bs.recommend.vo.health.OfflineRecomMaxEndTimeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.vo.assist.OrderParamVO;

import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-20 14:03
 * @since 1.0.0
 */
@Validated
@RestController
@RequestMapping("inner/assist")
public class InnerAssistController {

    public static final Logger LOGGER = LoggerFactory.getLogger(InnerAssistController.class);

    private final IAssistService assistService;

    public InnerAssistController(IAssistService assistService) {
        this.assistService = assistService;
    }

    /**
     * 购药订单妥投触发
     *
     * @param orderId
     * @param orderSN
     * @param recomIds
     *
     * @return
     */

    @PostMapping("order/complete")
    public ResponseVO<Void> orderComplete(OrderParamVO orderParamVO) {
        assistService.orderComplete(orderParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 患者用药提醒回调
     *
     * @param orderItemId
     *
     * @return
     */

    @PostMapping("remind")
    public ResponseVO<Void> remindCallback(Long orderItemId) {
        assistService.remindCallBack(orderItemId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 随访提醒回调
     *
     * @param recomId
     *
     * @return
     */

    @PostMapping("revisit")
    public ResponseVO<Void> revisitCallback() {
        assistService.revisitCallBack();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 患者用药提醒自动过期回调
     *
     * @param orderItemId
     *
     * @return
     */

    @PostMapping("remindValid")
    public ResponseVO<Void> remindValidCallback(Long orderItemId) {
        assistService.remindValidCallback(orderItemId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("/selectLongestDrugDueByDoctorPatientId")
    public ResponseVO<SimpleDrugRemindResponse> selectLongestDrugDueByDoctorPatientId(@RequestBody List<SimpleIdRequest> idRequestList) {
        return new ResponseVO<>(BaseExceptionCodes.SUCCESS, assistService.selectLongestDrugDueByDoctorPatientId(idRequestList));
    }

    /**
     * 批量获取线上线下处方的最大用药时间
     * 销售的获取患者最大的用药时间，包括线上处方和线下处方。如果两则都有，取较大的那个。
     *
     * @param idRequestList
     * @return {@link ResponseVO}<{@link OfflineRecomMaxEndTimeVO}>
     */
    @PostMapping("/batchGetOnlineAndOfflineMaxUseDrugTime")
    public ResponseVO<OfflineRecomMaxEndTimeVO> batchGetOnlineAndOfflineMaxUseDrugTime(@RequestBody List<SimpleIdRequest> idRequestList) {
        return new ResponseVO<>(BaseExceptionCodes.SUCCESS, assistService.batchGetOnlineAndOfflineMaxUseDrugTime(idRequestList));
    }

}
