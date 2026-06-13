package com.naiterui.ehp.bs.cms.modules.healthmall.model.sku;

import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.dto.label.LabelDTO;
import com.drstrong.health.product.model.dto.product.SupplierInfoDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.product.v3.AgreementSkuInfoVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/6/14 11:39
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("药品管理导出的公共字段")
public class SkuInfoVoExcel implements Serializable {

    private static final long serialVersionUID = -8596523624983972667L;

    public static final String WESTERN_FILE_NAME = "药品管理导出";

    private static final String SEMICOLON = ";";
    /**
     * 西药的表头
     */
    private static final List<String> WESTERN_HEAD_LIST = Lists.newArrayList("商品编码", "SKU编码", "后台品类", "展示品类", "SKU名称", "关联店铺", "关联供应商", "店铺价格", "药品标签", "SKU状态");

    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("要导出的数据")
    private List<AgreementSkuInfoVO> resultDataList;

    /**
     * 设置文件名
     */
    public String buildFileNameByProductType() {
        return WESTERN_FILE_NAME + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_CN);
    }

    /**
     * 设置表头
     *
     * @author liuqiuyi
     * @date 2023/6/14 10:28
     */
    public List<List<String>> buildHeader() {
        List<List<String>> list = Lists.newArrayListWithCapacity(WESTERN_HEAD_LIST.size());
        for (String head : WESTERN_HEAD_LIST) {
            List<String> headList = new ArrayList<>();
            headList.add(head);
            list.add(headList);
        }
        return list;
    }

    /**
     * 组装 excel 内容
     *
     * @author liuqiuyi
     * @date 2023/6/14 10:28
     */
    public List<List<String>> buildDataList() {
        // 最终的 excel 内容
        List<List<String>> resultList = Lists.newArrayListWithCapacity(resultDataList.size());
        for (AgreementSkuInfoVO skuInfoVO : resultDataList) {
            // 供应商名称
            String supplierNames = skuInfoVO.getSupplierInfoList().stream().map(SupplierInfoDTO::getSupplierName).collect(Collectors.joining(SEMICOLON));
            // 标签名称
            String labelNames = skuInfoVO.getLabelList().stream().map(LabelDTO::getLabelName).collect(Collectors.joining(SEMICOLON));

            List<String> valueList = Lists.newArrayList();
            valueList.add(skuInfoVO.getMedicineCode());
            valueList.add(skuInfoVO.getSkuCode());
            valueList.add(skuInfoVO.getBackCategoryName());
            valueList.add(skuInfoVO.getForegroundCategoryName());
            valueList.add(skuInfoVO.getSkuName());
            valueList.add(skuInfoVO.getStoreName());
            valueList.add(supplierNames);
            valueList.add(skuInfoVO.getSalePrice().toString());
            valueList.add(labelNames);
            valueList.add(skuInfoVO.getSkuStatusName());
            resultList.add(valueList);
        }
        return resultList;
    }
}
