package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.HospitalPatientInfoRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.cure.HospitalPatientInfoResult;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.eventtrace.model.event.content.ConsultEventContent;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/9/20 14:32
 * @ClassName: CureFeignClient
 * @Description : Cure服务的远程接口
 */
@FeignClient(name = ServiceNameConstants.CURE)
public interface CureFeignClient {

    /**
     * 批量获取医生对患者的诊费或默认诊费
     * @return
     */
    @PostMapping("/cure/inner/getDoctorFeeOrDefaultListByUcId")
    Result<Map<Long, Integer>> getDoctorFeeOrDefaultListByUcId(@RequestBody CureChargeFeeRequest request);

    /**
     * 批量获取诊费是默认的还是医生设置的，0默认，1医生设置
     * @return
     */
    @PostMapping("/cure/inner/getChargeSetDefaultOrDoctor")
    Result<Map<Long, Integer>> getChargeSetDefaultOrDoctor(@RequestBody CureChargeFeeRequest request);

    @GetMapping("/cure/inner/last-info")
    Result<CureConsultPatientDateVO> getLastInfo(@RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/cure/inner/consult/get-by-id")
    Result<CureConsultResponse> getCureConsultById(@RequestParam("consultId") Long consultId);

    @PostMapping("/cure/inner/consult/patientStartFree")
    Result<CureConsultVO> patientStartFreeConsult(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("groupId") String groupId);

    @GetMapping("/cure/inner/consult/getLatestBefore")
    Result<CureConsultResponse> getLatestConsultBefore(@RequestParam("Long") Long beforeTime, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/cure/inner/getDoctorFeeListByUcId/new")
    @ApiOperation(value = "批量获取医生对患者的诊费或默认诊费New", httpMethod = "GET")
    Result<Map<Long, List<CureConsultFeeResponse>>> getDoctorFeeListByUcIdNew(@RequestBody CureChargeFeeRequest request);

}
