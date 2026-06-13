package com.naiterui.ehp.bs.emr.controller.inner;


import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.dto.request.SimpleIdRequest;
import com.naiterui.ehp.bs.emr.service.IHealthArchivesService;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.vo.OfflineRecomMaxEndTimeVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OfflineCaseDetailVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OnlineCaseDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @author zkp
 */
@Slf4j
@Api(tags = "健康档案远程统一接口")
@RestController
@RequestMapping("/inner/health-archives")
public class InnerHealthArchivesController {


    @Autowired
    private IHealthArchivesService healthArchivesService;

    @Autowired
    private IPatientCaseService patientCaseService;


    @ApiOperation(value = "发送处方关联生成一条带处方病历")
    @PostMapping("/relation/case")
    public void saveRelationCase(@RequestBody OnlineCaseDetailVO param) {
        log.info("发处方生成病历 caseDetailVO:{}", JSONUtil.toJsonStr(param));
        healthArchivesService.saveRelationCase(param);
    }


    @ApiOperation(value = "线下病历详情")
    @PostMapping("/offline/case/detail")
    public ResponseVO<OfflineCaseDetailVO> getOfflineCaseDetail(@RequestParam String id) {
        log.info("处方服务获取线下病历详情 id:{}", id);
        AssertUtils.notNull(id, "病历id不能为空");
        OfflineCaseDetailVO data = healthArchivesService.getOfflineCaseDetailNoPermission(id).getData();
        return PublicService.returnResponseVO(data);
    }


    /**
     * 批量获取医患线下处方的最大用药结束时间
     *
     * @param simpleIdRequestList 简单请求id列表
     * @return {@link ResponseVO}<{@link List}<{@link OfflineRecomMaxEndTimeVO}>>
     */
    @PostMapping("/offline/batchGetOfflineRecomMaxEndTime")
    public ResponseVO<List<OfflineRecomMaxEndTimeVO>> batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(@RequestBody List<SimpleIdRequest> simpleIdRequestList) {
        log.info("批量获取医患线下处方的最大用药结束时间 params:{}", simpleIdRequestList);
        List<OfflineRecomMaxEndTimeVO> resultList = patientCaseService.batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(simpleIdRequestList);
        log.info("批量获取医患线下处方的最大用药结束时间 result:{}", resultList);
        return PublicService.returnResponseVO(resultList);
    }

    /**
     * 批量获取医患线下处方是否建档信息
     *
     * @param doctorId   医生id
     * @param patientIds 患者ids
     * @return {@link ResponseVO}<{@link Map}<{@link String}, {@link Long}>>
     */
    @PostMapping("/offline/batchGetArchive")
    public ResponseVO<Map<String, Long>> batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(@RequestParam("doctorId") Long doctorId,
                                                                                                @RequestBody Set<Long> patientIds) {
        log.info("batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds, doctorId={}, patientIds={}", doctorId, patientIds);
        Map<String, Long> stringLongMap = patientCaseService.batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(doctorId, patientIds);
        log.info("batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds result:{}", stringLongMap);
        return PublicService.returnResponseVO(stringLongMap);
    }

    @PostMapping("/offline/getIsArchiveByUcDoctorPatientId")
    public ResponseVO<Integer> getIsPatientDiseaseArchiveByUcDoctorPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("根据ucId获取患者线下病历是否建档map：ucPatientId:{}, ucDoctorId：{}", ucPatientId, ucDoctorId);
        Integer archive = patientCaseService.getIsPatientDiseaseArchiveMapByUcDoctorPatientId(ucDoctorId, ucPatientId);
        log.info("batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds result:{}", archive);
        return PublicService.returnResponseVO(archive);
    }

    @PostMapping("/online/case/invalid")
    public Result<Void> invalidByParentInstanceSn(@RequestParam("parentInstanceSn") String parentInstanceSn){
        log.info("invalidByParentInstanceSn, parentInstanceSn={}", parentInstanceSn);
        return healthArchivesService.invalidByParentInstanceSn(parentInstanceSn);
    }
}
