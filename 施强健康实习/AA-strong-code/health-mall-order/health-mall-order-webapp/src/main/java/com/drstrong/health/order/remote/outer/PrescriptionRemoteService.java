package com.drstrong.health.order.remote.outer;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.request.prescription.MallTreatmentPlanReq;
import com.drstrong.health.common.request.prescription.QueryAgreementRequest;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionBaseInfoDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.old.prescription.RecommendDetailVO;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.order.model.vo.MallHealthPrescriptionVO;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionCartVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @ClassName: PrescriptionRemoteService
 * @Author:fant
 * @Description: 处方远程接口服务
 * @Date:Create in 17:14 2022/1/14
 * @version: V1.0
 */
@FeignClient(name = "${feign.prescription.service.name}")
public interface PrescriptionRemoteService {

    @PostMapping("inner/prescription/batchQueryXdfImage")
    @ResponseBody
    ResponseVO<Map<String, String>> batchQueryXdfImage(@RequestBody List<String> prescriptionSnList);

    @PostMapping("inner/recommend/treatmentPlanFeeInfo")
    List<TreatmentPlanFeeInfo> getTreatmentPlanFeeInfo(@RequestBody List<String> instanceSnList);

    @PostMapping("inner/recommend/getInstanceSnByDoctorId")
    List<String> getInstanceSnByDoctorId(@RequestBody List<Long> doctorIds);

    @PostMapping("/inner/recommend/treatmentPlanInfo")
    MallPrescriptionResponse getTreatmentPlanInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList);

    @PostMapping("/inner/recommend/treatmentPlanInfo/v2")
    MallPrescriptionResponse getTreatmentPlanInfoV2(@RequestBody MallTreatmentPlanReq mallTreatmentPlanReq);

    @Deprecated
    @PostMapping("/inner/recommend/detailInfo/list")
    MallPrescriptionResponse getPrescriptionDetailInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList);

    @Deprecated
    @PostMapping("/inner/recommend/detailInfo/list/v2")
    MallPrescriptionResponse getPrescriptionDetailInfoV2(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList);

    @GetMapping("inner/health/prescription/getInfo")
    MallHealthPrescriptionVO getInfo(@RequestParam("prescriptionIds") Set<Long> prescriptionIds);


    /**
     * 中药处方信息
     *
     * @param prescriptionIds
     * @return
     */
    @PostMapping("inner/recommend/Chinese-prescription/list")
    List<MallPrescriptionDTO> getChinesePrescription(@RequestBody Set<Long> prescriptionIds);

    /**
     * 健康辅助方信息
     *
     * @param ids
     * @return
     */
    @PostMapping("inner/recommend/health-prescription/list")
    List<MallPrescriptionDTO> getMallHealthPrescription(@RequestBody Set<Long> ids);


    /**
     * 购物车查询，根据处方id返回按医生分组处方信息
     * @param prescriptionIds
     * @return
     */
    @PostMapping("inner/recommend/mallGroupByDoctor")
    List<MallPrescriptionCartVO> mallGroupByDoctor(@RequestBody Set<Long> prescriptionIds);


    /**
     * 获取处方基本信息
     * @param serialNumbers
     * @return
     */
    @PostMapping("inner/recommend/prescription/base-info")
    List<MallPrescriptionBaseInfoDTO> getPrescriptionBaseInfo(@RequestBody Set<String> serialNumbers);


    /**
     * 更新处方状态
     * @param ids
     * @param status
     */
    @Deprecated
    @PostMapping("/inner/prescription/update")
    void updatePrescription(@RequestParam("ids") Set<Long> ids, @RequestParam("status") Integer status);

    /**
     * 更新健康辅助方状态
     *
     * @author liuqiuyi
     * @date 2023/9/20 16:20
     */
    @Deprecated
    @PostMapping("inner/health/prescription/updateHealthPrescription")
    void updateHealthPrescription(@RequestParam("ids") List<Long> ids, @RequestParam("status") Integer status);

    /**
     * 处方状态变更，包括父处方状态变更
     *
     * @author liuqiuyi
     * @date 2025/8/11 15:09
     */
    @PostMapping("/inner/recommend-status/update")
    ResponseVO<Boolean> updateRecommendStatus(@RequestBody RecommendStateRequest recommendStateRequest);

    /**
     * 根据处方ID查询处方详情
     * <p/> 包含中西药处方、健康辅助方
     *
     * @author liuqiuyi
     * @date 2023/8/26 13:58
     */
    @PostMapping("/inner/recommend/detail/ids")
    RecommendDetailVO queryRecommendDetailByIds(@RequestBody QueryRecommendDetailRequest queryRecommendDetailRequest);

    /**
     * 根据处方id或者编号，查询基本信息
     *
     * @author liuqiuyi
     * @date 2023/10/25 9:36
     */
    @PostMapping("/inner/recommend/query/base-info")
    List<MallPrescriptionBaseInfoDTO> queryRecommendBaseInfo(@RequestBody QueryRecommendDetailRequest queryRecommendBaseRequest);

    @PostMapping("/inner/recom/list")
    List<MedicationRecomExtendBO> listRecom(@RequestBody Set<Long> recomIds);

    @ApiOperation(value = "【内部调用】-处方模板使用校验")
    @PostMapping("/inner/prescription-business-relation/queryByAgreementRequest")
    Result<List<AgreementPrescriptionResponse>> queryByAgreementRequest(@RequestBody QueryAgreementRequest queryAgreementRequest);

}
