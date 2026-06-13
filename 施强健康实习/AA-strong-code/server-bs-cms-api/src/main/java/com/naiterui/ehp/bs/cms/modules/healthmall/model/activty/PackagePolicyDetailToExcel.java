package com.naiterui.ehp.bs.cms.modules.healthmall.model.activty;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.enums.EarningPolicyTypeEnum;
import com.drstrong.health.product.model.response.incentive.PackageIncentivePolicyDetailVO;
import com.drstrong.health.product.model.response.incentive.SkuIncentivePolicyVO;
import com.drstrong.health.product.model.response.incentive.excel.PackageIncentivePolicyDetailExcelVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * huangpeng
 * 2023/7/10 14:00
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("套餐的激励政策需要")
public class PackagePolicyDetailToExcel implements Serializable {

    private static final long serialVersionUID = 3073786688339935694L;

    private static final String PACKAGE_FILE_NAME = "%s套餐政策导出";
    private static final String PER_CENT = "%";
    private static final String YUAN = "元";
    private static final String IS_NO = "无";

    /**
     * 激励政策导出,固定的表格头
     */
    private static final List<String> EXCEL_HEAD_LIST = Lists.newArrayList("套餐名称", "后台一级品类", "sku名称", "店铺", "利润率");

    @ApiModelProperty("文件名称")
    private String fileName;

    @ApiModelProperty("所有的表头")
    private List<List<String>> allHeaderNames;

    @ApiModelProperty("动态表头")
    private List<String> dynamicHeaderNames;

    @ApiModelProperty("套餐的政策信息")
    private PackageIncentivePolicyDetailExcelVO packageIncentivePolicyDetailExcelVO;

    /**
     * 设置文件名称
     */
    public PackagePolicyDetailToExcel buildFileNameByProductType() {
        String storeName = packageIncentivePolicyDetailExcelVO.getPackageIncentivePolicyDetailVOList().get(0).getStoreName();
        String fileName = String.format(PACKAGE_FILE_NAME, storeName) + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_CN);
        this.fileName = fileName;
        return this;
    }

    /**
     * 设置表头
     */
    public PackagePolicyDetailToExcel buildHeader() {
        Map<Long, Map<Long, String>> storePolicyConfigIdsMap = packageIncentivePolicyDetailExcelVO.getStorePolicyConfigIdsMap();
        // 获取所有的收益配置项
        List<String> earningNames = storePolicyConfigIdsMap.entrySet().stream()
                .flatMap(longMapEntry -> longMapEntry.getValue().values().stream()).distinct().collect(Collectors.toList());
        List<List<String>> list = Lists.newArrayListWithCapacity(earningNames.size());
        // 设置固定的表格头
        for (String head : EXCEL_HEAD_LIST) {
            List<String> headList = new ArrayList<>();
            headList.add(head);
            list.add(headList);
        }
        // 根据激励配置,设置动态的表格头
        for (String head : earningNames) {
            List<String> headList = new ArrayList<>();
            headList.add(head);
            list.add(headList);
        }
        this.dynamicHeaderNames = earningNames;
        this.allHeaderNames = list;
        return this;
    }

    /**
     * 组装 excel 内容
     */
    public List<List<String>> buildDataList() {
        // 获取所有的 sku 政策信息
        List<PackageIncentivePolicyDetailVO> skuIncentivePolicyDetailVOList = packageIncentivePolicyDetailExcelVO.getPackageIncentivePolicyDetailVOList();
        // 最终的 excel 内容
        List<List<String>> resultList = Lists.newArrayListWithCapacity(skuIncentivePolicyDetailVOList.size());
        skuIncentivePolicyDetailVOList.forEach(skuIncentivePolicyDetailVO -> {
            // 计算利润率
            String profit = Objects.nonNull(skuIncentivePolicyDetailVO.getProfit()) && NumberUtil.isGreaterOrEqual(skuIncentivePolicyDetailVO.getProfit(), BigDecimal.ZERO) ?
                    skuIncentivePolicyDetailVO.getProfit().toString() + PER_CENT : StrPool.DASHED;
            // 获取政策信息
            Map<String, SkuIncentivePolicyVO> configNamePolicyVoMap = skuIncentivePolicyDetailVO.getSkuIncentivePolicyList().stream().collect(Collectors.toMap(SkuIncentivePolicyVO::getPolicyConfigName, dto -> dto, (v1, v2) -> v1));
            // 组装 excel 数据内容
            List<String> valueList = Lists.newArrayListWithCapacity(12);
            valueList.add(skuIncentivePolicyDetailVO.getActivityPackageName());
            valueList.add(skuIncentivePolicyDetailVO.getBackCategoryName());
            valueList.add(skuIncentivePolicyDetailVO.getSkuName());
            valueList.add(skuIncentivePolicyDetailVO.getStoreName());
            valueList.add(profit);
            // 获取动态表头名称
            this.dynamicHeaderNames.forEach(headerName -> {
                SkuIncentivePolicyVO skuIncentivePolicyVO = configNamePolicyVoMap.get(headerName);
                if (Objects.isNull(skuIncentivePolicyVO)) {
                    valueList.add(IS_NO);
                } else {
                    valueList.add(buildIncentivePolicyValue(skuIncentivePolicyVO));
                }
            });
            resultList.add(valueList);
        });
        return resultList;
    }

    /**
     * 组装动态表头的值
     */
    private String buildIncentivePolicyValue(SkuIncentivePolicyVO skuIncentivePolicyVO) {
        if (Objects.equals(skuIncentivePolicyVO.getPolicyType(), EarningPolicyTypeEnum.FIXEDNESS.getCode())) {
            return EarningPolicyTypeEnum.FIXEDNESS.getValue() + StrPool.C_COMMA + skuIncentivePolicyVO.getPolicyValue() + YUAN;
        } else if (Objects.equals(skuIncentivePolicyVO.getPolicyType(), EarningPolicyTypeEnum.SCALE.getCode())) {
            return EarningPolicyTypeEnum.SCALE.getValue() + StrPool.C_COMMA + skuIncentivePolicyVO.getPolicyValue() + PER_CENT;
        } else if (Objects.equals(skuIncentivePolicyVO.getPolicyType(), EarningPolicyTypeEnum.NONE.getCode())) {
            return EarningPolicyTypeEnum.NONE.getValue();
        }
        return CharSequenceUtil.EMPTY;
    }
}
