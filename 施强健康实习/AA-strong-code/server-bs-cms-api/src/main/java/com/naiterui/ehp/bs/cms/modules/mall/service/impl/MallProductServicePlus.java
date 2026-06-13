package com.naiterui.ehp.bs.cms.modules.mall.service.impl;

import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.product.ProductInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.RecordHospitalDTO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author zkp
 * @Date 2022/8/8 16:56
 **/
@Slf4j
@Service
public class MallProductServicePlus {

    @Resource
    private ChineseRemoteApi chineseRemoteApi;


    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    OrderRemoteApi orderRemoteApi;


    /**
     * 根据id获取药材信息
     * @return
     */
    public void convertChineseMedicineDetail(List<MedicineDetail> medicineDetails, Long doctorId){
        if (CollectionUtils.isEmpty(medicineDetails)){
            return;
        }
        RecordHospitalDTO recordHospitalByDoctor = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        Integer agencyId = recordHospitalByDoctor.getId();

        Map<Long, MedicineDetail> detailMap = medicineDetails.stream().collect(Collectors.toMap(MedicineDetail::getId, Function.identity()));

        medicineDetails.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<Long> ids = medicineDetails.stream().map(t -> t.getId()).collect(Collectors.toList());
        QueryChineseSkuRequest request = buildQueryChineseSkuRequest(ids, agencyId);
        log.info("调用商城获取药材信息，request：{}", request);
        ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);

        if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())){
            log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
        }
        List<ChineseSkuInfoExtendVO> skuInfoExtendVOList = resultVO.getData().getChineseSkuInfoExtendVOList();


        skuInfoExtendVOList.stream().filter(Objects::nonNull).forEach(skuExtendVO -> {
            MedicineDetail medicineDetail = detailMap.get(skuExtendVO.getMedicineId());
            if (Objects.isNull(medicineDetail)){
                log.error("调用商城获取药材信息失败 商城medicationId:{}，未找到原药材列表对应关系！",skuExtendVO.getMedicineId());
                return;
            }
            medicineDetail.setName(skuExtendVO.getMedicineName());
            medicineDetail.setCode(skuExtendVO.getSkuCode());
            medicineDetail.setPrice(BigDecimalUtil.F2Y(skuExtendVO.getPrice().multiply(medicineDetail.getDecoctionGram())));
        });
    }



    /**
     * 中药常用方药材详情转换
     * @return
     */
    public void convertCustomChineseMedicineDetail(List<MedicineDetailBO> medicineDetails, Long doctorId){

        if (CollectionUtils.isEmpty(medicineDetails)){
            return;
        }

        RecordHospitalDTO recordHospitalByDoctor = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        Integer agencyId = recordHospitalByDoctor.getId();

        List<Long> ids = medicineDetails.stream().map(MedicineDetailBO::getId).collect(Collectors.toList());

        Map<Long, MedicineDetailBO> detailMap = medicineDetails.stream().collect(Collectors.toMap(MedicineDetailBO::getId, Function.identity()));


        QueryChineseSkuRequest request = buildQueryChineseSkuRequest(ids, agencyId);
        log.info("调用商城获取药材信息，request：{}", request);
        ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);

        if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())){
            log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
            return;
        }
        List<ChineseSkuInfoExtendVO> skuInfoExtendVOList = resultVO.getData().getChineseSkuInfoExtendVOList();
        skuInfoExtendVOList.stream().filter(Objects::nonNull).forEach(skuExtendVO -> {
            MedicineDetailBO medicineDetailBO = detailMap.get(skuExtendVO.getMedicineId());
            if (Objects.isNull(medicineDetailBO)){
                log.error("调用商城获取药材信息失败 商城medicationId:{}，未找到原药材列表对应关系！",skuExtendVO.getMedicineId());
                return;
            }
            medicineDetailBO.setName(skuExtendVO.getMedicineName());
            medicineDetailBO.setGramPrice(skuExtendVO.getPrice());
            medicineDetailBO.setPrice(BigDecimalUtil.F2Y(skuExtendVO.getPrice().multiply(medicineDetailBO.getDecoctionGram())));
        });


    }

    /**
     * 根据处方 id 获取订单信息
     *
     * @author liuqiuyi
     * @date 2022/9/3 17:08
     */
    public List<OrderInfoDTO> getOrderByPrescriptionId(Long prescriptionId, Integer prescriptionType) {
        List<OrderInfoDTO> orderInfoDTOList = Lists.newArrayList();
        try {
            orderInfoDTOList = orderRemoteApi.getOrderByPrescriptionId(prescriptionId, prescriptionType);
        } catch (Exception e) {
            log.error("根据处方id调用商城order服务获取订单信息失败!param:{},{}", prescriptionId, prescriptionType, e);
        }
        return orderInfoDTOList;
    }

    private QueryChineseSkuRequest buildQueryChineseSkuRequest(List<Long> ids, Integer agencyId) {
        QueryChineseSkuRequest request = new QueryChineseSkuRequest();
        request.setAgencyId(agencyId.longValue());
        request.setMedicineIdList(new HashSet<>(ids));
        return request;
    }
}
