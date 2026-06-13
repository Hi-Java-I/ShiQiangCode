package com.naiterui.ehp.bs.cms.modules.prescription.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.drstrong.health.common.enums.PrescriptionEfficientStatusEnum;
import com.drstrong.health.common.enums.PrescriptionUseStateEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 跟进状态转换
 *
 * @author zzw
 * @date
 */
public class EfficientStatusConverter implements Converter<Integer> {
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
        String sourceTypeName = StringUtils.EMPTY;
        if (Objects.nonNull(value)) {
            sourceTypeName = PrescriptionEfficientStatusEnum.getDescByValue(value);
        }
        return new CellData(sourceTypeName);
    }
}
