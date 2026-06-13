package com.naiterui.ehp.bs.cms.modules.healthmall.model.sku;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.dto.label.LabelDTO;
import com.drstrong.health.product.model.enums.EarningPolicyTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.incentive.SkuIncentivePolicyDetailVO;
import com.drstrong.health.product.model.response.incentive.SkuIncentivePolicyVO;
import com.drstrong.health.product.model.response.incentive.excel.SkuIncentivePolicyDetailExcelVO;
import com.drstrong.health.product.model.response.store.v3.SupplierInfoVO;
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
 * @author liuqiuyi
 * @date 2023/6/14 09:36
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("药品管理的激励政策")
public class SkuPolicyDetailToExcel implements Serializable {

	private static final long serialVersionUID = 3073786688339935694L;

	private static final String WESTERN_FILE_NAME = "药品政策导出";
	private static final String SEMICOLON = ";";
	private static final String PER_CENT = "%";
	private static final String YUAN = "元";
	private static final String IS_NO = "无";

	/**
	 * sku激励政策导出,固定的表格头
	 */
	private static final List<String> EXCEL_HEAD_LIST = Lists.newArrayList("SKU编码", "后台品类", "SKU名称", "关联店铺", "关联供应商", "药品标签", "利润率");

	@ApiModelProperty("文件名称")
	private String fileName;

	@ApiModelProperty("所有的表头")
	private List<List<String>> allHeaderNames;

	@ApiModelProperty("动态表头")
	private List<String> dynamicHeaderNames;

	@ApiModelProperty("sku的政策信息")
	private SkuIncentivePolicyDetailExcelVO skuIncentivePolicyDetailExcelVO;

	/**
	 * 设置文件名称
	 */
	public SkuPolicyDetailToExcel buildFileNameByProductType() {
		this.fileName = WESTERN_FILE_NAME + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_CN);;
		return this;
	}

	/**
	 * 设置表头
	 *
	 * @author liuqiuyi
	 * @date 2023/6/14 10:28
	 */
	public SkuPolicyDetailToExcel buildHeader() {
		Map<Long, Map<Long, String>> storePolicyConfigIdsMap = skuIncentivePolicyDetailExcelVO.getStorePolicyConfigIdsMap();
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
		// 根据 sku 的激励配置,设置动态的表格头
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
	 *
	 * @author liuqiuyi
	 * @date 2023/6/14 10:28
	 */
	public List<List<String>> buildDataList() {
		// 获取所有的 sku 政策信息
		List<SkuIncentivePolicyDetailVO> skuIncentivePolicyDetailVOList = skuIncentivePolicyDetailExcelVO.getSkuIncentivePolicyDetailVOList();
		// 最终的 excel 内容
		List<List<String>> resultList = Lists.newArrayListWithCapacity(skuIncentivePolicyDetailVOList.size());

		skuIncentivePolicyDetailVOList.forEach(skuIncentivePolicyDetailVO -> {
			// 供应商名称
			String supplierNames = skuIncentivePolicyDetailVO.getSupplierInfoList().stream().map(SupplierInfoVO::getSupplierName).collect(Collectors.joining(SEMICOLON));
			// 标签名称
			String labelNames = skuIncentivePolicyDetailVO.getSkuLabelList().stream().map(LabelDTO::getLabelName).collect(Collectors.joining(SEMICOLON));
			// 计算利润率
			String profit = Objects.nonNull(skuIncentivePolicyDetailVO.getProfit()) && NumberUtil.isGreaterOrEqual(skuIncentivePolicyDetailVO.getProfit(), BigDecimal.ZERO) ?
					skuIncentivePolicyDetailVO.getProfit().toString() + PER_CENT : StrPool.DASHED;
			// 获取 sku 的政策信息
			Map<String, SkuIncentivePolicyVO> configNamePolicyVoMap = skuIncentivePolicyDetailVO.getSkuIncentivePolicyList().stream().collect(Collectors.toMap(SkuIncentivePolicyVO::getPolicyConfigName, dto -> dto, (v1, v2) -> v1));
			// 组装 excel 数据内容
			List<String> valueList = Lists.newArrayList();
			valueList.add(skuIncentivePolicyDetailVO.getSkuCode());
			valueList.add(skuIncentivePolicyDetailVO.getBackCategoryName());
			valueList.add(skuIncentivePolicyDetailVO.getSkuName());
			valueList.add(skuIncentivePolicyDetailVO.getStoreName());
			valueList.add(supplierNames);
			valueList.add(labelNames);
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
	 *
	 * @author liuqiuyi
	 * @date 2023/6/14 10:28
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
