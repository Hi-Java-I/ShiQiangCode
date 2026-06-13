package com.naiterui.ehp.bs.doctor.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.IB2cFeignClient;
import com.naiterui.ehp.bs.doctor.service.IMedicationRecomSerivce;
import com.naiterui.ehp.bs.doctor.vo.GloableConfigVo;
import com.naiterui.ehp.bs.doctor.vo.medication.MedicatioInventorySaleVO;
import com.naiterui.ehp.bs.doctor.vo.medication.MedicationDefaultUsageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Api(tags = "medicationApi")
@RequestMapping("medication")
@RestController
public class MedicationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationController.class);

    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private ProductController productController;
    @Autowired
    private IMedicationRecomSerivce iMedicationRecomSerivce;

    @Value("${usage.default.medicationCycle:30}")
    private Integer usageDefaultMedicationCycle;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    /**
     * 获取商品库存信息
     */
    @ApiOperation(value = "获取商品库存信息接口", notes = "用法用量-根据商品skuids查询商品预售、库存、限购细信息", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "skuIds", value = "药品skuId集合", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "nums", value = "药品数量", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")
    })
    @RequestMapping("/getInventoryInfo")
    public ResponseVO<List<MedicatioInventorySaleVO>> getInventoryInfo(@RequestParam Long doctorId, Long patientId,
                                                                       @RequestParam("skuIds") List<Long> skuIds, @RequestParam("nums") List<Integer> nums) throws Exception {
        return productController.getInventoryInfo(doctorId, patientId, skuIds, nums);
    }

    /**
     * 获取药品的默认用法用量
     */
    @ApiOperation(value = "药品的默认用法用量", notes = "推荐时药品的默认用法用量", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuIds", value = "药品skuId字符串(1,2)", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "token", value = "token", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping("getDefaultUsage")
    public ResponseVO<List<MedicationDefaultUsageVO>> getDefaultUsage(@RequestParam("skuIds") List<Long> skuIds) throws Exception {
        LOGGER.info("获取药品的默认用法用量,skuIds:{}", skuIds);
        List<MedicationDefaultUsageVO> voList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(skuIds)) {
            List<MedicationDefaultUsageBO> medicationDefaultUsageBOList = productBussinessRemoteApi.getMedicineDefaultUsage(skuIds.stream().collect(Collectors.toSet())).getData();
            if (CollectionUtil.isNotEmpty(medicationDefaultUsageBOList)) {
                Map<Long, MedicationDefaultUsageBO> boMap = medicationDefaultUsageBOList.stream().collect(Collectors.toMap(MedicationDefaultUsageBO::getSkuId, Function.identity()));
                if (MapUtils.isNotEmpty(boMap)) {
                    for (MedicationDefaultUsageBO bo : boMap.values()) {
                        MedicationDefaultUsageVO vo = new MedicationDefaultUsageVO();
                        vo.setSkuId(bo.getSkuId());
                        vo.setDosageCount(bo.getDosageCount());
                        vo.setDosageCycle(bo.getDosageCycle());
                        vo.setDosageCycleUnit(bo.getDosageCycleUnit());
                        vo.setDosageStr(bo.getDosageStr());
                        vo.setEachDosageCount(bo.getEachDosageCount());
                        vo.setEachDoseUnit(bo.getEachDoseUnit());
                        vo.setPackagSpec(bo.getPackagSpec());
                        vo.setQuantityUnit(bo.getQuantityUnit());
                        vo.setUsageMethod(bo.getUsageMethod());
                        vo.setUsageTime(bo.getUsageTime());
                        //为0则配置成默认值
                        vo.setMedicationCycle((Objects.equals(bo.getMedicationCycle(), 0)) ? usageDefaultMedicationCycle : bo.getMedicationCycle());
                        if ("需要时".equals(bo.getDosageCycleUnit()) || "必要时".equals(bo.getDosageCycleUnit())) {
                            vo.setDosageStr(bo.getDosageCycleUnit());
                        }
                        if ("隔日".equals(bo.getDosageCycleUnit()) ) {
                            vo.setDosageCycle(1d);
                        }
                        voList.add(vo);
                    }
                }
            }
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, voList);
    }


    /**
     * 2.21版本 获取自定义及旧版本用法用量
     */
    @ApiOperation(value = "获取自定义及旧版本用法用量", notes = "获取自定义及旧版本用法用量", httpMethod = "Get")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "类型 0 全部 1.服用时间 2.服用方式 3.用量 4.单位 5.用药周期", required = true, dataType = "long", paramType = "query"),

    })
    @GetMapping("/getUsage")
    public ResponseVO<GloableConfigVo> getUsage(@RequestParam Long doctorId, @RequestParam Integer type) {
        GloableConfigVo usage = iMedicationRecomSerivce.getUsage(doctorId, type);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, usage);
    }


    /**
     * 2.21版本 获取自定义及旧版本用法用量
     */
    @ApiOperation(value = "获取默认用法用量", notes = "获取默认用法用量", httpMethod = "Get")
    @ApiImplicitParams({
    })
    @GetMapping("/getUsageInfo")
    public ResponseVO<GloableConfigVo> getUsageInfo() {
        GloableConfigVo usage = iMedicationRecomSerivce.getUsageInfo();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, usage);
    }


    /**
     * 2.21版本 新增自定义用法用量相关
     */
    @ApiOperation(value = "新增自定义及旧版本用法用量", notes = "获取自定义及旧版本用法用量", httpMethod = "post")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "type", value = "类型 1.服用时间 2.服用方式 3.用量 4.单位 5.用药周期", required = true, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "medicineDosage ", value = "用量单位 type 3的时候传,每日2次 传1-日-2，每周1次传 1-周-1 ", required = false, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "name", value = "标签字段 1，2，4，5时候传", required = false, dataType = "String", paramType = "form"),

    })
    @PostMapping("/addUsage")
    public String addUsage(@RequestParam(value = "doctorId") Long doctorId, @RequestParam(value = "type") Integer type,
                           @RequestParam(value = "medicineDosage", required = false) String medicineDosage, @RequestParam(value = "name", required = false) String name) throws BusinessException {
        LOGGER.info("新增自定义及旧版本用法用量：doctorId {} type {}  medicineDosage{} name {}", doctorId, type, medicineDosage, name);
        GloableConfigVo gloableConfigVo = iMedicationRecomSerivce.addUsage(doctorId, type, medicineDosage, name);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, gloableConfigVo);
    }

}
