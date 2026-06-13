package com.naiterui.ehp.bs.doctor.enums;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorByConfigResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * @author liuqiuyi
 * @date 2025/10/20 19:47
 */
@AllArgsConstructor
@Getter
public enum MyDataConfigEnum {
    /**
     *
     */
    WAIT_CURE_CNT(1, "接诊数", "waitCureCnt"),
    REOM_CNT(2, "已购数/开具处方数", "recomBuyCnt,recomCnt"),
    FOLLOW_UP_APPOINTMENT_CNT(3, "复诊预约数", "followUpAppointmentCnt"),
    BD_SERVICE_CNT(4, "医助服务患者人次", "bdServiceCnt"),
    ;

    private final Integer code;
    private final String title;
    private final String fieldNameStr;

    public static MyDataConfigEnum getByCode(Integer code) {
        for (MyDataConfigEnum value : MyDataConfigEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new RuntimeException("未找到对应的枚举");
    }

    /**
     * 根据配置项组装返回值
     *
     * @author liuqiuyi
     * @date 2025/10/20 20:46
     */
    public static List<MyDataDoctorByConfigResponse> buildMyDataDoctorByConfigResponseList(MyDataDoctorResponse doctorNewFiveData, List<Integer> businessCodeList) {
        if (ObjectUtil.isNull(doctorNewFiveData)) {
            return Lists.newArrayList();
        }
        Map<String, Object> fileNameValueMap = BeanUtil.beanToMap(doctorNewFiveData);
        List<MyDataDoctorByConfigResponse> doctorByConfigResponseList = Lists.newArrayList();
        for (MyDataConfigEnum myDataConfigEnum : MyDataConfigEnum.values()) {
            // 传入 code 为空时,默认显示所有
            if (CollectionUtil.isNotEmpty(businessCodeList) && !businessCodeList.contains(myDataConfigEnum.getCode())) {
                continue;
            }
            String[] fieldName = myDataConfigEnum.getFieldNameStr().split(",");
            // 如果字段为多个,拼接展示,否则直接返回,还需要处理值为 0 时,显示暂无
            if (fieldName.length == 1) {
                Object fileNameValue = fileNameValueMap.getOrDefault(fieldName[0], "0");
                if (ObjectUtil.equals("0", fileNameValue) || Integer.parseInt(fileNameValue.toString()) <= 0) {
                    fileNameValue = "暂无";
                }
                MyDataDoctorByConfigResponse myDataDoctorByConfigResponse = MyDataDoctorByConfigResponse.builder()
                        .businessCode(myDataConfigEnum.getCode())
                        .title(myDataConfigEnum.getTitle())
                        .dataValue(fileNameValue.toString())
                        .build();
                doctorByConfigResponseList.add(myDataDoctorByConfigResponse);
            } else {
                List<Object> fileNameValueList = Lists.newArrayList();
                for (String field : fieldName) {
                    Object fileNameValue = fileNameValueMap.getOrDefault(field, "0");
                    fileNameValueList.add(fileNameValue);
                }
                String dataValue;
                // 多个参数的情况下,最后一个字段不为0,表示有值,否则为暂无
                if (ObjectUtil.notEqual("0", CollectionUtil.getLast(fileNameValueList).toString())) {
                    dataValue = CollectionUtil.join(fileNameValueList, "/");
                } else {
                    dataValue = "暂无";
                }
                MyDataDoctorByConfigResponse myDataDoctorByConfigResponse = MyDataDoctorByConfigResponse.builder()
                        .businessCode(myDataConfigEnum.getCode())
                        .title(myDataConfigEnum.getTitle())
                        .dataValue(dataValue)
                        .build();
                doctorByConfigResponseList.add(myDataDoctorByConfigResponse);
            }
        }
        return doctorByConfigResponseList;
    }
}
