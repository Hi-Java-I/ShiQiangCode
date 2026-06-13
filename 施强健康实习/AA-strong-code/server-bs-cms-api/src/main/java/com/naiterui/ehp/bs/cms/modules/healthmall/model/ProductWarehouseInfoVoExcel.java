package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.response.product.ProductWarehouseInfoVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description ProductWarehouseInfoVoExcel
 * @since 2023/10/10
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("商品库导出的公共字段")
public class ProductWarehouseInfoVoExcel implements Serializable {

    private static final long serialVersionUID = 5048422233514291406L;

    private static final String FILE_NAME = "商品库导出";

    private static final List<String> FILE_HEAD_LIST = Lists.newArrayList("SPU编码", "商品名称", "后台品类", "通用名", "安全分类", "药理分类", "批准文号/注册码", "生产企业", "SPU创建时间", "SPU更新时间", "规格编码", "规格名称", "规格", "规格创建时间", "规格更新时间");

    @ApiModelProperty("要导出的数据")
    private List<ProductWarehouseInfoVO> resultDataList;

    /**
     * 设置文件名
     */
    public String buildFileName() {
        return FILE_NAME + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_CN);
    }

    /**
     * 设置表头
     */
    public List<List<String>> buildHeader() {
        List<List<String>> list = Lists.newArrayListWithCapacity(FILE_HEAD_LIST.size());
        for (String head : FILE_HEAD_LIST) {
            List<String> headList = new ArrayList<>();
            headList.add(head);
            list.add(headList);
        }
        return list;
    }

    /**
     * 组装 excel 内容
     */
    public List<List<String>> buildDataList() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<List<String>> resultList = Lists.newArrayListWithCapacity(resultDataList.size());
        for (ProductWarehouseInfoVO vo : resultDataList) {
            List<String> valueList = Lists.newArrayList();
            valueList.add(vo.getMedicineCode());
            valueList.add(vo.getMedicineName());
            valueList.add(vo.getBackstageCategoryNamePath());
            valueList.add(vo.getCommonName());
            valueList.add(vo.getSecurityClassification());
            valueList.add(vo.getPharmacologicalClassification());
            valueList.add(vo.getApprovalNumber());
            valueList.add(vo.getProductionEnterprise());
            valueList.add(sdf.format(vo.getSpuCreateTime()));
            valueList.add(sdf.format(vo.getSpuUpdateTime()));
            valueList.add(vo.getSpecCode());
            valueList.add(vo.getSpecName());
            valueList.add(vo.getPackingSpec());
            valueList.add(Objects.nonNull(vo.getCreateTime()) ? sdf.format(vo.getCreateTime()) : null);
            valueList.add(Objects.nonNull(vo.getUpdateTime()) ? sdf.format(vo.getUpdateTime()) : null);
            resultList.add(valueList);
        }
        return resultList;
    }

}
