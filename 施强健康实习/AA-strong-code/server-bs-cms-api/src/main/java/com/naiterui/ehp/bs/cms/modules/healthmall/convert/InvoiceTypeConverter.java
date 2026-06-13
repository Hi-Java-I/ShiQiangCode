package com.naiterui.ehp.bs.cms.modules.healthmall.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.drstrong.health.order.constants.enums.BaseCode;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.constants.enums.InvoiceTypeEnum;
import com.drstrong.health.postsale.constants.PayChannelEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * 发票状态转换
 *
 * @author liuqiuyi
 * @date 2022/1/10 19:28
 */
public class InvoiceTypeConverter implements Converter<Integer> {
	@Override
	public Class supportJavaTypeKey() {
		return null;
	}

	@Override
	public CellDataTypeEnum supportExcelTypeKey() {
		return null;
	}

	@Override
	public Integer convertToJavaData(CellData cellData, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
		return null;
	}

	@Override
	public CellData convertToExcelData(Integer value, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
		String invoiceStatusName = Optional.ofNullable(BaseCode.getByCode(InvoiceTypeEnum.class, value)).map(InvoiceTypeEnum::getName).orElse("");
		return new CellData(invoiceStatusName);
	}
}
