package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.DoctorAssistantServiceStatisticsVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author liping
 * @since 2022/7/4
 */
@RequestMapping("inner/bigData")
@RestController
public class BigDataController {

    @Autowired
    private BigDataService bigDataService;

    /**
     * 获取医助服务人次
     * @param ucDoctorId
     * @param dateStr
     * @return
     */
    @GetMapping("/getDoctorAssistantServiceCnt")
    @ApiOperation(value = "获取医助服务人次", httpMethod = "GET")
    public Result<Integer> getDoctorAssistantServiceCnt(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                        @RequestParam("dateStr") String dateStr) {

        return Result.success(bigDataService.getDoctorAssistantServiceCnt(ucDoctorId, dateStr));
    }

    /**
     * 获取医生年度医助服务人次
     *
     * @param ucDoctorId
     * @param year
     * @return
     */
    @GetMapping("/getDoctorYearDoctorAssistantServiceCnt")
    @ApiOperation(value = "获取医生年度医助服务次数", httpMethod = "GET")
    public Result<Integer> getDoctorYearDoctorAssistantServiceCnt(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                  @RequestParam("year") String year) {

        return Result.success(bigDataService.getDoctorYearDoctorAssistantServiceCnt(ucDoctorId, year));
    }

    /**
     * 获取医生月销售积分
     *
     * @param doctorId 医生非用户中心id
     * @param dateStr    年月字符串，yyyy-MM
     * @return {@link Result}<{@link Long}>
     */
    @GetMapping("/getDoctorMonthSaleScore")
    @ApiOperation(value = "获取医生月销售积分", httpMethod = "GET")
    public Result<Long> getDoctorMonthSaleScore(@RequestParam("doctorId") Long doctorId,
                                                @RequestParam("dateStr") String dateStr) {

        return Result.success(bigDataService.getDoctorMonthSaleScore(doctorId, dateStr));
    }


    /**
     * 获取医生的医助服务统计信息
     *
     * @param ucDoctorId 医生用户中心id
     * @param yearMonth 年月字符串，yyyy-MM
     * @return
     */
    @GetMapping("/getDoctorAssistantServiceStatistics")
    @ApiOperation(value = "获取医生的医助服务统计信息", httpMethod = "GET")
    public DoctorAssistantServiceStatisticsVO getDoctorAssistantServiceStatistics(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                  @RequestParam("yearMonth") String yearMonth) {
        return bigDataService.getDoctorAssistantServiceStatistics(ucDoctorId, yearMonth);
    }

    @GetMapping("/getDoctorAssistantServiceStatisticsResponseVo")
    @ApiOperation(value = "获取医生的医助服务统计信息ResponseVo", httpMethod = "GET")
    public ResponseVO<DoctorAssistantServiceStatisticsVO> getDoctorAssistantServiceStatisticsResponseVo(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                                        @RequestParam("yearMonth") String yearMonth) {
        return PublicService.returnResponseVO(bigDataService.getDoctorAssistantServiceStatistics(ucDoctorId, yearMonth));
    }

    @GetMapping("/getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId")
    @ApiOperation(value = "获取该医生与患者的服务次数", httpMethod = "GET")
    public ResponseVO<Integer> getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                         @RequestParam("ucPatientId") Long ucPatientId){
        return PublicService.returnResponseVO(bigDataService.getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId));
    }
}
