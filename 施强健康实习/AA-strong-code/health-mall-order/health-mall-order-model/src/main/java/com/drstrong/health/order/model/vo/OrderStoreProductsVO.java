package com.drstrong.health.order.model.vo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName: OrderProductsVO
 * @Author:fant
 * @Description: 订单商品卡片集对象
 * @Date:Create in 16:00 2021/12/2
 * @version: v1.0.0
 */
@Data
@ApiModel("订单中的商品列表对象")
public class OrderStoreProductsVO implements Serializable {
    private static final long serialVersionUID = 8298483348566270414L;
    /**
     * 待付款/已取消状态非空，其他拆分后的子订单可为空
     */
    @ApiModelProperty(value = "店铺名称")
    private String storeName;
    @ApiModelProperty(value = "店铺Id")
    private Long storeId;
    @ApiModelProperty(value = "供应商Id")
    private Long supplierId;
    @ApiModelProperty("商品集合")
    private List<ProductVO> productList;
    @ApiModelProperty("商品分组集合")
    private List<ProductExtraVO> productGroupList;
    @ApiModelProperty("商品供应商集合")
    private List<ProductExtraVO> productExtraVOList;
    @ApiModelProperty(value = "健康辅助方ids", hidden = true)
    private Set<Long> healthIds;
    @ApiModelProperty(value = "当前店铺商品总价", hidden = true)
    private BigDecimal storeTotalAmount;

    public List<ProductExtraVO> getProductExtraVOList() {
        if (CollUtil.isNotEmpty(productList)) {
            Map<Integer, List<ProductVO>> map = productList.stream().collect(Collectors.groupingBy(ProductVO::getBuyWay));

            List<ProductExtraVO> result = Lists.newArrayList();
            if (MapUtil.isNotEmpty(map)) {
                map.keySet().forEach(key -> {
                    ProductExtraVO productExtraVO = new ProductExtraVO();
                    productExtraVO.setProductType(Objects.requireNonNull(BuyWayEnum.getByCode(key)).getProductType());
                    productExtraVO.setProductList(map.get(key));
                    result.add(productExtraVO);
                });
            }
            return result;
        }
        return Lists.newArrayList();
    }

    /**
     * 与orderItemDO的差异： storeName  packValue  productLink
     */
    @Data
    @ApiModel("订单商品明细")
    public static class ProductExtraVO implements Serializable {
        private static final long serialVersionUID = 261230558447523128L;

        private Integer productType;

        private BigDecimal totalProductAmount;
        private BigDecimal totalPayAmount;

        @ApiModelProperty("商品集合")
        private List<ProductVO> productList;

        public BigDecimal getTotalPayAmount() {
            return productList.stream().map(x -> {
                if (null == x.getPayAmount()) {
                    return BigDecimal.ZERO;
                } else {
                    return x.getPayAmount();
                }
            }).reduce(BigDecimal.ZERO, BigDecimal::add);
        }


        public BigDecimal getTotalProductAmount() {
            return productList.stream().map(x -> {
                if (null == x.getPayAmount()) {
                    return BigDecimal.ZERO;
                } else {
                    return x.getPayAmount();
                }
            }).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }



    @Data
    @ApiModel("订单中的商品明细对象")
    public static class ProductVO implements Serializable {
        private static final long serialVersionUID = 261230558447523128L;
        @ApiModelProperty("商品id")
        private Long productId;
        @ApiModelProperty("购买方式")
        private Integer buyWay;
        @ApiModelProperty("商品编码")
        private String spuCode;
        @ApiModelProperty("商品主图")
        private String masterImageUrl;
        @ApiModelProperty("商品skuId")
        private Long skuId;
        @ApiModelProperty("商品skuCode")
        private String skuCode;
        @ApiModelProperty("商品skuName")
        private String skuName;
        @ApiModelProperty("商品标题")
        private String productName;
        @ApiModelProperty("规格")
        private String packValue;
        @ApiModelProperty("商品价格")
        private BigDecimal productAmount;
        @ApiModelProperty("付款价格")
        private BigDecimal payAmount;
        @ApiModelProperty(value = "店铺Id", allowEmptyValue = true)
        private Long storeId;
        @ApiModelProperty(value = "店铺名称", allowEmptyValue = true)
        private String storeName;
        @ApiModelProperty("库存数量")
        private Integer stockNum;
        @ApiModelProperty(value = "商品属性",hidden = true)
        private Integer commAttribute;
        @ApiModelProperty(value = "商品属性icon",hidden = true)
        private String commAttributeIcon;
        @ApiModelProperty(value = "健康辅助方id", hidden = true)
        private Long healthId;
        @ApiModelProperty(value = "健康辅助方id", hidden = true)
        private Map<Long, Integer> healthIdAndQuantityMap;
        @ApiModelProperty(value = "处方编号", hidden = true)
        private String prescriptionSn;
        @ApiModelProperty("数量")
        private Integer quantity;
        @ApiModelProperty(value = "三方药店商品进货价",hidden = true)
        private BigDecimal purchasePrice;
        @ApiModelProperty(value = "商品分类id",hidden = true)
        private Long productCategoryId;
        @ApiModelProperty("商品链接")
        private String productLink;
        @ApiModelProperty("购物车id")
        private Long shopCartId;

        public BigDecimal getProductAmount() {
            return null != productAmount ? productAmount : BigDecimal.ZERO;
        }

        public BigDecimal getPayAmount() {
            return null != payAmount ? payAmount : BigDecimal.ZERO;
        }
    }
}
