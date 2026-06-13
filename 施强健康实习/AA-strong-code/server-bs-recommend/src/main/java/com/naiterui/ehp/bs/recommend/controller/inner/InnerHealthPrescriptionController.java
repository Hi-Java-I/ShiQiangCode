package com.naiterui.ehp.bs.recommend.controller.inner;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.health.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * @Auther: zkp
 * @Date: 2021/7/10
 */

@Slf4j
@RestController
@RequestMapping("/inner/health/prescription")
public class InnerHealthPrescriptionController {


    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @GetMapping("/getHealthPrescription")
    public ResponseVO<List<HealthPrescriptionVO>> getHealthPrescription(@RequestParam("recomIds") Set<Long> recomIds){
        return PublicService.returnResponseVO(healthPrescriptionService.getHealthPrescriptionList(recomIds));
    }


    @GetMapping("/detail")
    public ResponseVO<HealthPrescriptionDetailVO> detail(@RequestParam Long prescriptionId) throws BusinessException {
        return PublicService.returnResponseVO(healthPrescriptionService.getDetail(prescriptionId));
    }

    @GetMapping("/getHealthPrescriptionDetail")
    public ResponseVO<List<DrHealthPrescriptionDetail>> getHealthPrescription(@RequestParam("recomId") Long recomId){
        return PublicService.returnResponseVO(healthPrescriptionService.getHealthPrescriptionDetail(recomId));
    }

    @GetMapping("/deleteHealthPrescription")
    public void deleteHealthPrescription(@RequestParam("recomId") Long recomId){
        healthPrescriptionService.deleteHealthPrescription(recomId);
    }


    @GetMapping("/deleteHealthPrescriptions")
    public void deleteHealthPrescription(@RequestParam("recomIds") List<Long> recomIds){
        healthPrescriptionService.updateHealthPrescription(recomIds, 5);
    }

    @Deprecated
    @PostMapping("/updateHealthPrescription")
    public void updateHealthPrescription(@RequestParam("ids") List<Long> ids, @RequestParam("status") Integer status){
        if (CollectionUtils.isEmpty(ids)){
            log.error("更新辅助方状态, 辅助方id为空！");
            return;
        }
        log.info("更新辅助方状态:ids:{},status:{}", ids, status);
        healthPrescriptionService.updateHealthPrescription(ids, status);
    }


    @PostMapping("/updateHealthPrescriptionPrice")
    public void updateHealthPrescriptionPrice(@RequestParam("skuId") Long skuId, @RequestParam("price") Integer price){
        healthPrescriptionService.updateHealthPrescriptionPrice(skuId, price);
    }

    @GetMapping("/getInfoList")
    public ResponseVO<List<HealthPrescriptionInfoVO>> getInfoList(@RequestParam("prescriptionIds") Set<Long> prescriptionIds){
        return PublicService.returnResponseVO(healthPrescriptionService.getInfo(prescriptionIds));
    }

    /**
     * 健康辅助方列表
     * new
     */
    @PostMapping("/health/aid/List")
    public ResponseVO<List<HealthPrescriptionProductVO>> getHealthPrescriptionListByIdList(@RequestBody List<Long> idList) {
        log.info("[getHealthPrescriptionListByIdList] idList:{}", idList);
        return PublicService.returnResponseVO(healthPrescriptionService.getHealthPrescriptionListByIdList(idList));
    }

    @GetMapping("/getInfo")
    public MallHealthPrescriptionVO getInfo(@RequestParam("prescriptionIds") Set<Long> prescriptionIds){
        MallHealthPrescriptionVO mallHealthPrescriptionVO = new MallHealthPrescriptionVO();
        List<HealthPrescriptionInfoVO> list = healthPrescriptionService.getInfo(prescriptionIds);
        mallHealthPrescriptionVO.setHealthPrescriptionInfoVOS(list);
        return mallHealthPrescriptionVO;
    }

    @PostMapping("/prescription/list")
    @ApiOperation("根据健康辅助方编号查找健康辅助方")
    public List<MallPrescriptionBaseInfoDTO> getPrescriptionList(@RequestBody List<String> serialNumbers){
        return healthPrescriptionService.getPrescriptionList(serialNumbers);
    }

}
