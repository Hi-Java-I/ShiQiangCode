package com.naiterui.ehp.bs.cms.modules.drugblacklist.dto;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklist;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zws
 */
@Data
@ApiModel("患者药品黑名单修改")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDrugBlacklistDTO {
    @ApiModelProperty("药品黑名单id")
    private Long id;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("状态：0关闭 1开启")
    private Integer status;

    @ApiModelProperty("商品id列表")
    private List<Long> productIdList;

    @ApiModelProperty("创建时间")
    private Date createdAt;


    {
        //初始化信息
        status = 1;
    }

    /**
     * 通过该参数构建患者药品黑名单
     */
    public PatientDrugBlacklist buildPatientDrugBlacklist() {
        return PatientDrugBlacklist.builder()
                .id(this.getId())
                .patientId(this.getPatientId())
                .ucPatientId(this.getUcPatientId())
                .status(this.getStatus())
                .createdAt(this.getCreatedAt()).build();
    }

    /**
     * 通过该参数构建患者药品黑名单详情，默认为西药
     */
    public List<PatientDrugBlacklistItem> buildPatientDrugBlacklistItem(List<Product> productList, List<PatientDrugBlacklistItem> patientDrugBlacklistItemExistList) {
        Map<Long, Product> productIdMap = productList.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, PatientDrugBlacklistItem> productIdPatientDrugBlacklistItemMap = patientDrugBlacklistItemExistList.stream().collect(Collectors.toMap(PatientDrugBlacklistItem::getProductId, Function.identity()));
        return productIdList.stream().distinct().map(x -> {
                    Product product = Optional.ofNullable(productIdMap.get(x)).orElseThrow(() -> new BusinessException("该药品不存在"));
                    PatientDrugBlacklistItem patientDrugBlacklistItem = Optional.ofNullable(productIdPatientDrugBlacklistItemMap.get(x)).orElse(PatientDrugBlacklistItem.builder().build());
                    return PatientDrugBlacklistItem.builder()
                            .id(patientDrugBlacklistItem.getId())
                            .patientDrugBlacklistId(this.getId())
                            .productId(x)
                            .productNumber(product.getNumber())
                            .productName(product.getName().trim())
                            .productCommonName(product.getCommonName().trim())
                            .build();
                }
        ).collect(Collectors.toList());
    }

    /**
     * 保存参数校验
     */
    public void checkSaveParam() {
        boolean saveParam = Objects.nonNull(this.getPatientId()) || Objects.nonNull(this.getUcPatientId());
        Ensure.that(saveParam).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        this.setId(null);
        this.setCreatedAt(new Date());
    }

    /**
     * 更新参数校验
     */
    public void checkUpdateParam() {
        boolean updateParam = Objects.nonNull(this.getId());
        Ensure.that(updateParam).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        this.setPatientId(null);
        this.setUcPatientId(null);
    }
}
