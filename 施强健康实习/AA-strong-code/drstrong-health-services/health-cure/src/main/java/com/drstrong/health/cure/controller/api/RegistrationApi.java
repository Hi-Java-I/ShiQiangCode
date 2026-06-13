package com.drstrong.health.cure.controller.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.cure.dto.request.CureReserveOrderRequest;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.service.IReserveSourceRelationService;
import com.drstrong.health.cure.service.reserve.IDrReserveStatisticsService;
import com.drstrong.health.cure.service.reserve.cahce.PatientScanReserveCacheManager;
import com.drstrong.health.cure.vo.reserve.CureReserveOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/2
 */
@Slf4j
@RestController
@Api(tags = "线下挂号内部调用")
@RequestMapping("/cure/reservation")
public class RegistrationApi {

    @Autowired
    ICureReserveOrderService cureReserveOrderService;

    @Resource
    private PatientScanReserveCacheManager patientScanReserveCacheManager;


    @Resource
    IDrReserveStatisticsService drReserveStatisticsService;

    @Resource
    IReserveSourceRelationService reserveSourceRelationService;


    @RequestMapping("/list")
    @ApiOperation(value = "预约列表", httpMethod = "POST")
    public PageResult<CureReserveOrderVO> list(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                               @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                               @RequestBody CureReserveOrderRequest cureReserveOrderRequest) {
        log.info("预约列表 远程请求入参 current:{},size:{},cureReserveOrderRequest:{}", current,size,cureReserveOrderRequest);
        return cureReserveOrderService.queryPage(current,size,cureReserveOrderRequest);
    }

    /**
     * 预约详情
     *
     * @param reserveId
     * @return
     */
    @RequestMapping("/detail")
    @ApiOperation(value = "预约详情", httpMethod = "POST")
    public CureReserveOrderVO detail(@RequestParam(value = "reserveId", required = false) Long reserveId) {
        log.info("预约详情 远程请求入参 reserveId:{}", reserveId);
        return cureReserveOrderService.detail(reserveId);
    }


    /**
     * 设置患者扫码缓存
     *
     * @param reserveId
     * @return
     */
    @PostMapping("/setScanCache")
    @ApiOperation(value = "预约详情", httpMethod = "POST")
    public Result<Void> setScanCache(@RequestParam(value = "reserveId") Long reserveId) {
        log.info("患者扫码复诊预约缓存 reserveId:{}", reserveId);
        patientScanReserveCacheManager.setCache(reserveId);
        return Result.success();
    }

    /**
     * 根据医生ID查询最近的一条消息：明日预约复诊
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/drReserveStatistics/last")
    @ApiOperation(value = "根据医生ID查询最近的一条消息：明日预约复诊", httpMethod = "GET")
    public CommonResponse<ReserveStatisticsResponse> getLastDrReserveStatistics(@RequestParam(value = "ucDoctorId") Long ucDoctorId) {
        log.info("getLastDrReserveStatistics 根据医生ID查询最近的一条消息：明日预约复诊 ucDoctorId:{}", ucDoctorId);
        return drReserveStatisticsService.getLastDrReserveStatistics(ucDoctorId);
    }

    @PostMapping("/list/reserve-source-relation")
    @ApiOperation(value = "批量查询预约单来源表", httpMethod = "POST")
    public Result<List<ReserveSourceRelationResponse>> listReserveSourceRelation(@RequestBody List<String> businessIds) {
        return Result.success(reserveSourceRelationService.listReserveSourceRelation(businessIds));
    }
}
