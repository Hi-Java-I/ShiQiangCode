package com.drstrong.health.assistant.controller;

import cn.hutool.core.lang.Assert;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.feign.AdAssistantFeignClient;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.model.request.bonus.BonusRequest;
import com.drstrong.health.assistant.model.response.bonus.BonusDetailResponse;
import com.drstrong.health.assistant.model.response.bonus.BonusResponse;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.service.IDataAnalyseService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/doctor-assistant/bonus")
@Api(tags = "医生助手-绩效统计")
@Slf4j
public class BonusController {

    @Resource
    private AdAssistantFeignClient adAssistantFeignClient;


    @Resource
    private IDataAnalyseService dataAnalyseService;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private PatientFacade patientFacade;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @PostMapping("/page")
    @ApiOperation(value = "销售提成统计——分页查询")
    public Result<PageResult<BonusResponse>> page(@RequestBody BonusRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null) throw new BusinessException("筛选时间不得为空");
        request.setErpIdSet(dataAnalyseService.getDoctorAssistantErpSnSet());
        request.setErpId(dataAnalyseService.getDoctorAssistantErpSn(request));
        return adAssistantFeignClient.page(request);
    }
    @PostMapping("/excel")
    @ApiOperation(value = "销售提成统计——查询——导出")
    public void excel(@RequestBody BonusRequest request, HttpServletResponse response) throws IOException {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null) throw new BusinessException("筛选时间不得为空");
        request.setErpIdSet(dataAnalyseService.getDoctorAssistantErpSnSet());
        request.setErpId(dataAnalyseService.getDoctorAssistantErpSn(request));
        List<BonusResponse> listResult = adAssistantFeignClient.list(request).getData();
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("销售提成统计", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        Assert.isFalse(CollectionUtils.isEmpty(listResult), () -> new BusinessException("数据为空"));
        listResult.forEach(i->i.setPendingWorkOrderBuyRateStr((i.getPendingWorkOrderBuyRate()!=null?i.getPendingWorkOrderBuyRate().toString():"0")+"%"));
        EasyExcel.write(response.getOutputStream(), BonusResponse.class).sheet("销售提成统计表").doWrite(listResult);
    }

    @PostMapping("/detail/page")
    @ApiOperation(value = "销售提成统计——详情——分页查询")
    public Result<PageResult<BonusDetailResponse>> detailPage(@RequestBody BonusRequest request) {
        Result<PageResult<BonusDetailResponse>> result = adAssistantFeignClient.detailPage(request);
        if (result.isSuccess() && cn.strong.common.utils.CollectionUtils.isNotEmpty(result.getData().getList())){
           List<BonusDetailResponse> list = result.getData().getList();
           buildBonusDetailResponse(list);
        }
        return result;
    }

    @PostMapping("/detail/excel")
    @ApiOperation(value = "销售提成统计——详情——导出")
    public void detailExcel(@RequestBody BonusRequest request, HttpServletResponse response) throws IOException {
        List<BonusDetailResponse> listResult = adAssistantFeignClient.detailList(request).getData();
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("提成明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        Assert.isFalse(CollectionUtils.isEmpty(listResult), () -> new BusinessException("数据为空"));
        EasyExcel.write(response.getOutputStream(), BonusDetailResponse.class).sheet("销售提成统计表").doWrite(listResult);
    }


    public void buildBonusDetailResponse(List<BonusDetailResponse> list){
        if (CollectionUtils.isEmpty(list)) return;
        // 获取工单类型BonusDetailResponse::getWorkOrderId
        List<Long> idList = list.stream().map(i->Long.parseLong(i.getWorkOrderId())).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> resultList = Collections.emptyList();
        try {
            cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(idList);
            resultList = result.getData();
        } catch (Exception e) {
            log.error("获取中台工单信息失败 e:{}", e.toString());
        }
        Map<Long,WorkOrderInfoRespDto> respDtoMap = Optional.ofNullable(resultList).orElse(new ArrayList<>()).stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId,i->i));
        // 获取患者ID
        List<Long> patientIdList = list.stream().map(BonusDetailResponse::getUcPatientId).collect(Collectors.toList());
        List<PatientVO> patientList = Collections.emptyList();
        try {
            Result<List<PatientVO>>  result = patientFacade.selectByUcUserIds(patientIdList);
            patientList = result.getData();
        } catch (Exception e) {
            log.error("获取患者信息失败 e:{}", e.toString());
        }
        Map<Long,PatientVO> patientVOMap = Optional.ofNullable(patientList).orElse(new ArrayList<>()).stream().collect(Collectors.toMap(PatientVO::getUcUserId,i->i));

        for (BonusDetailResponse resp : list) {
            WorkOrderInfoRespDto workOrderInfoRespDto = respDtoMap.get(Long.valueOf(resp.getWorkOrderId()));
            if (workOrderInfoRespDto != null){
                resp.setBusinessType(workOrderInfoRespDto.getBusinessType());
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderInfoRespDto.getExtraInfo());
                String privateGroupId = extraInfoDTO.getAssistantPatientGroupId();
                if (StringUtils.isBlank(privateGroupId)) {
                    PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId());
                    privateGroupId = groupInfo.getPrivateGroupId();
                }
                resp.setDoctorPatientGroupId(extraInfoDTO.getDoctorPatientGroupId());
                resp.setAssistantPatientGroupId(privateGroupId);
                resp.setGuideConsultGroupId(extraInfoDTO.getGuideConsultGroupId());
            }
            PatientVO patientVO = patientVOMap.get(resp.getUcPatientId());
            if (patientVO != null){
                resp.setPatientId(patientVO.getId());
            }
        }
    }
    private HealthExtraInfo parseExtraInfoJson(String extraInfoJson) {
        Ensure.that(extraInfoJson).isNotNullOrEmpty().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return JSON.parseObject(extraInfoJson, HealthExtraInfo.class);
    }

}
