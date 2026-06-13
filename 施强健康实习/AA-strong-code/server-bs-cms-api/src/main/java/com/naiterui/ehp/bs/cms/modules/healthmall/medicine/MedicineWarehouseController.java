package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.product.model.dto.medicine.ChineseMedicineBaseDTO;
import com.drstrong.health.product.model.dto.medicine.MedicineWarehouseBaseDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.medicine.MedicineSpecRequest;
import com.drstrong.health.product.model.request.medicine.MedicineWarehouseQueryRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.medicine.MedicineSpecVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.MedicineWarehouseRemoteApi;
import com.drstrong.health.product.remote.api.product.SkuManageRemoteApi;
import com.drstrong.health.ware.model.request.SupplierThresholdInfo;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.remote.api.SupplierManageRemoteApi;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 药材库查询
 *
 * @author liuqiuyi
 * @date 2023/6/20 14:38
 */
@Slf4j
@RestController
@Api(tags = "药材库")
@RequestMapping("/auth/mall/medicine")
public class MedicineWarehouseController {
    @Resource
    private MedicineWarehouseRemoteApi medicineWarehouseRemoteApi;

    @Resource
    private SkuManageRemoteApi skuManageRemoteApi;

    @Resource
    private SupplierManageRemoteApi supplierManageRemoteApi;

    /**
     * 查询药材库基础信息的统一入口
     *
     * @author liuqiuyi
     * @date 2023/6/20 14:40
     */
    @PostMapping({"/page/query"})
    public ResultVO<? extends PageVO<? extends MedicineWarehouseBaseDTO>> pageQuery(@RequestBody @Valid MedicineWarehouseQueryRequest medicineWarehouseQueryRequest) {
        if (ObjectUtil.equal(ProductTypeEnum.MEDICINE.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            return medicineWarehouseRemoteApi.pageWesternQuery(medicineWarehouseQueryRequest);
        } else if (ObjectUtil.equal(ProductTypeEnum.CHINESE_PATENT.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            return medicineWarehouseRemoteApi.pageChinesePatentQuery(medicineWarehouseQueryRequest);
        } else if (ObjectUtil.equal(ProductTypeEnum.HEALTH.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            return medicineWarehouseRemoteApi.pageHealthQuery(medicineWarehouseQueryRequest);
        } else if (ObjectUtil.equal(ProductTypeEnum.AGREEMENT.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            return medicineWarehouseRemoteApi.pageAgreementQuery(medicineWarehouseQueryRequest);
        } else if (ObjectUtil.equal(ProductTypeEnum.CHINESE.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            return medicineWarehouseRemoteApi.pageChineseQuery(medicineWarehouseQueryRequest);
        }
        return ResultVO.success();
    }

    /**
     * 供应商sku统一规格查询(分为中药/其他)
     *
     * @param medicineWarehouseQueryRequest
     * @return
     */
    @PostMapping({"/page/specQuery"})
    public ResultVO<PageVO<MedicineSpecVO>> pageSpecQuery(@RequestBody @Valid MedicineWarehouseQueryRequest medicineWarehouseQueryRequest) {
        if (ObjectUtil.equal(ProductTypeEnum.CHINESE.getCode(), medicineWarehouseQueryRequest.getProductType())) {
            PageVO<ChineseMedicineBaseDTO> pageVOResultVO = medicineWarehouseRemoteApi.pageChineseQuery(medicineWarehouseQueryRequest).getData();
            List<MedicineSpecVO> result = Lists.newArrayList();
            for (ChineseMedicineBaseDTO chineseMedicineBaseDTO : pageVOResultVO.getResult()) {
                MedicineSpecVO vo = new MedicineSpecVO();
                vo.setCategoryType(chineseMedicineBaseDTO.getProductType());
                vo.setMedicineId(chineseMedicineBaseDTO.getMedicineId());
                vo.setSpecCode(chineseMedicineBaseDTO.getMedicineCode());
                vo.setSpecName(chineseMedicineBaseDTO.getMedicineName());
                vo.setDosageForm(chineseMedicineBaseDTO.getDosageForm());
                result.add(vo);
            }
            return ResultVO.success(PageVO.buildPageVO(pageVOResultVO.getPageNo(), pageVOResultVO.getPageSize(), pageVOResultVO.getTotalCount(), result));
        } else {
            MedicineSpecRequest medicineRequest = new MedicineSpecRequest();
            medicineRequest.setSearchName(medicineWarehouseQueryRequest.getSearchKey());
            medicineRequest.setPageSize(medicineWarehouseQueryRequest.getPageSize());
            medicineRequest.setPageNo(medicineWarehouseQueryRequest.getPageNo());
            SupplierInfoResponse supplierInfoResponse = supplierManageRemoteApi.getSupplierInfo(medicineWarehouseQueryRequest.getSupplierId()).getData();
            ResultVO<PageVO<MedicineSpecVO>> pageVOResultVO = skuManageRemoteApi.queryMedicineSpecInfoPage(medicineRequest);
            if (Objects.nonNull(supplierInfoResponse) && Objects.nonNull(supplierInfoResponse.getSupplierThresholdInfo())) {
                Map<Long, SupplierThresholdInfo> categoryIdAndSupplierThresholdInfoMap = supplierInfoResponse.getSupplierThresholdInfo().stream().collect(Collectors.toMap(SupplierThresholdInfo::getCategoryId, Function.identity()));
                for (MedicineSpecVO medicineSpecVO : pageVOResultVO.getData().getResult()) {
                    SupplierThresholdInfo supplierThresholdInfo = categoryIdAndSupplierThresholdInfoMap.get(medicineSpecVO.getTopBackstageCategoryId());
                    if (Objects.nonNull(supplierThresholdInfo)) {
                        medicineSpecVO.setThreshold(supplierThresholdInfo.getThresholdValue());
                    } else {
                        medicineSpecVO.setThreshold(BigDecimal.ZERO);
                    }
                }
            }
            return pageVOResultVO;
        }
    }
}
