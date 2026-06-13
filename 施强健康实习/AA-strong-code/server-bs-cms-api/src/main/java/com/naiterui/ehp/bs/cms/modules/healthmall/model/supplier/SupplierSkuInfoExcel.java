package com.naiterui.ehp.bs.cms.modules.healthmall.model.supplier;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.SupplierSkuExcel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 最新的供应商导出对象
 * <p> 中药、西药、协定方的表头不一致 </>
 *
 * @author liuqiuyi
 * @date 2023/6/26 16:30
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("最新的供应商导出对象")
public class SupplierSkuInfoExcel implements Serializable {
    private static final long serialVersionUID = 7481698287370778548L;

    /**
     * 由于历史原因，这里的字段类型和 product 服务中的 skuType 无法完全一致
     */
    private static final Integer CHINESE = 1;
    private static final Integer WESTERN = 2;
    private static final Integer HEALTH_PRODUCTS = 3;
    private static final Integer AGREEMENT = 4;

    private static final String CHINESE_FILE_NAME = "供应商中药材导出明细";
    private static final String WESTERN_FILE_NAME = "供应商西药导出明细";
    private static final String HEALTH_PRODUCTS_FILE_NAME = "供应商保健品导出明细";
    private static final String AGREEMENT_FILE_NAME = "供应商协定方（预制）导出明细";
    private static final String DEFAULT_FILE_NAME = "供应商商品导出明细";
    private static final String SEMICOLON = ";";

    /**
     * 协定方的表头
     */
    private static final List<String> AGREEMENT_HEAD_LIST = Lists.newArrayList("供应商药品规格编码", "协定方（预制）规格编码", "协定方（预制）规格名称", "实物库存", "库存阈值", "合作状态");

    /**
     * 西药的表头
     */
    private static final List<String> WESTERN_HEAD_LIST = Lists.newArrayList("供应商药品规格编码", "药品规格编码", "药品规格名称", "实物库存", "库存阈值", "合作状态");

    /**
     * 中药的表头
     */
    private static final List<String> CHINESE_HEAD_LIST = Lists.newArrayList("供应商编码", "中药材编码", "药材名称", "实物库存", "库存阈值", "合作状态","剂型");


    private static final HashMap<Integer, String> CODE_FILE_NAME_MAP = Maps.newHashMapWithExpectedSize(5);
    private static final HashMap<Integer, List<String>> CODE_HEAD_LIST_MAP = Maps.newHashMapWithExpectedSize(5);

    static {
        CODE_FILE_NAME_MAP.put(CHINESE, CHINESE_FILE_NAME);
        CODE_FILE_NAME_MAP.put(WESTERN, WESTERN_FILE_NAME);
        CODE_FILE_NAME_MAP.put(HEALTH_PRODUCTS, HEALTH_PRODUCTS_FILE_NAME);
        CODE_FILE_NAME_MAP.put(AGREEMENT, AGREEMENT_FILE_NAME);

        CODE_HEAD_LIST_MAP.put(CHINESE, CHINESE_HEAD_LIST);
        CODE_HEAD_LIST_MAP.put(WESTERN, WESTERN_HEAD_LIST);
        CODE_HEAD_LIST_MAP.put(AGREEMENT, AGREEMENT_HEAD_LIST);
    }


    @ApiModelProperty("药品类型：1-中药材，2-西药，3-保健品")
    private Integer goodsType;


    @ApiModelProperty("要导出的数据")
    private List<SupplierSkuExcel> resultDataList;

    /**
     * 设置文件名称
     *
     * @author liuqiuyi
     * @date 2023/6/14 10:23
     */
    public String buildFileNameByGoodsType() {
        return CODE_FILE_NAME_MAP.getOrDefault(goodsType, DEFAULT_FILE_NAME) + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_CN);
    }

    /**
     * 设置表头
     *
     * @author liuqiuyi
     * @date 2023/6/14 10:28
     */
    public List<List<String>> buildHeader() {
        List<String> headInfoList = CODE_HEAD_LIST_MAP.get(goodsType);
        if (CollectionUtil.isEmpty(headInfoList)) {
            throw new BusinessException("未找到对应的类型的表格头设置");
        }
        List<List<String>> list = Lists.newArrayListWithCapacity(headInfoList.size());
        for (String head : headInfoList) {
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
        for (SupplierSkuExcel skuInfoVO : resultDataList) {
            List<String> valueList = Lists.newArrayListWithCapacity(8);
            valueList.add(skuInfoVO.getGoodsCode());
            valueList.add(skuInfoVO.getProductDicCode());
            valueList.add(skuInfoVO.getProductDicName());
            valueList.add(skuInfoVO.getPhysicalQuantityStr());
            valueList.add(skuInfoVO.getThreshold());
            valueList.add(skuInfoVO.getGoodsStatusName());
            if (CHINESE.equals(goodsType)) {
                valueList.add(skuInfoVO.getDosageForm());
            }
            resultList.add(valueList);
        }
        return resultList;
    }
}
