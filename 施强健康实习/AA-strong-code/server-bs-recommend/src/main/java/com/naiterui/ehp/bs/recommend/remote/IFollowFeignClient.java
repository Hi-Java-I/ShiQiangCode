package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.followup.remote.domain.dto.FollowUpCheckNewDTO;
import com.drstrong.health.followup.remote.domain.dto.MedicationCycleGenerateDTO;
import com.drstrong.health.followup.remote.domain.vo.CheckNewFollowUpCard;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.FOLLOWUP)
public interface IFollowFeignClient {


    /**
     * 创建线下处方随访计划
     * @param dto
     * @return
     */
    @PostMapping("/inner/followup/offlinePres/create")
    CommonResponse<String> onlinePresCreate(@RequestBody MedicationCycleGenerateDTO dto);


    /**
     * 取消线下处方随访计划
     * @param dto
     * @return
     */
    @PostMapping("/inner/followup/cancel")
    CommonResponse<String> cancel(@RequestParam("serialNumber") String serialNumber);

    /**
     * 线下处方生成编辑：删除后新增
     */
    @PostMapping("/inner/followup/offlinePres/delete")
    CommonResponse<Void> offlinePresDeleteFollowupPlan(@RequestParam("serialNumber") String serialNumber);

    /**
     * 查询有正在进行随访的处方患者
     * @param serialNumberList
     * @return
     */
    @PostMapping("/inner/followup/getFollowingSerialNumberUcPatientIdList")
    CommonResponse<List<Long>> getFollowingSerialNumberUcPatientIdList(@RequestParam("serialNumberList") List<String> serialNumberList);

    /**
     * 查询新老疗效跟踪
     *
     * 有处方笺，则查询新老及用药计划id；
     * 有businessId，里面存储了用药计划id或随访计划id。
     */
    @PostMapping("/followup/plan/card/checkNewFollowUp")
    CommonResponse<CheckNewFollowUpCard> checkNewFollowUp(@RequestBody FollowUpCheckNewDTO follow);

}
