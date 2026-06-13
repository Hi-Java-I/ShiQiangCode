package com.naiterui.ehp.bs.cms.modules.recommend.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.naiterui.ehp.bp.bo.serve.NoticeBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardUpdateRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardInfoResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankResponse;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.RecordHospitalDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

//@FeignClient(name = "ad", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = FeignConfiguration.class)
public interface IDoctorFeignClient {

    /**
     * 换绑退团
     * @param memberId
     * @param teamId
     * @param memberType
     * @return
     */
    @PostMapping("inner/team/exitGroup")
    ResponseVO<Void> exitGroup(@RequestParam("userId") Long memberId, @RequestParam("teamId") Long teamId, @RequestParam("userType") Integer memberType) throws BusinessException;


    /**
     * 获取BD所在团队teamId
     * @param memberId
     * @param doctorIds
     * @return
     */
    @GetMapping("/inner/team/getBdTeamId")
    List<Long> getBdTeamIds(@RequestParam("memberId") Long memberId, @RequestParam("doctorIds") List<Long> doctorIds) throws BusinessException;


    /**
     * 获取医生互联网医院信息
     * @param doctorId
     * @return
     * @throws com.naiterui.ehp.bp.support.exception.BusinessException
     */
    @GetMapping("/inner/recordHospital/info/byDoctor")
    RecordHospitalDTO getRecordHospitalByDoctor(@RequestParam("doctorId") Long doctorId) throws com.naiterui.ehp.bp.support.exception.BusinessException;

    @GetMapping("/inner/doctor/bankcard/info")
    BankCardInfoResponse bankcardInfo(@RequestParam("bankCardId") Long bankCardId, @RequestParam("doctorId") Long doctorId);

    @GetMapping("/bankcard/bank")
    List<BankResponse> bankList();

    @PostMapping("/inner/doctor/bankcard/cms/save")
    Void saveBankCardForCms(@RequestBody BankCardUpdateRequest bankCardUpdateRequest);

    /**
     * 批量发送医生系统通知
     *
     * @param noticePushMqRequest
     * @return
     */
    @PostMapping("/inner/notify/doctor/system/batchSend")
    Result<Void> batchSendDoctorNotice(@RequestBody List<NoticePushMqRequest> noticePushMqRequest);
}
