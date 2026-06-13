package com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.export;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/17
 * Time: 20:31
 * @author Administrator
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@HeadRowHeight(value = 30)
@ContentRowHeight(value = 25)
@ColumnWidth(value = 30)
public class HospitalDataStatExcel {

    @ExcelProperty(value = "医院名称")
    private String hospitalName;

    @ExcelProperty(value = "销售额")
    private String sales;

    @ExcelProperty(value = "新增患者数")
    private Integer patient_cnt;

    @ExcelProperty(value = "注册医生数")
    private Integer doctor_cnt;

    @ExcelProperty(value = "活跃医生数")
    private Integer active_cnt;

    @ExcelProperty(value = "全病程服务人次")
    private Integer service_cnt;

    @ExcelProperty(value = "复诊预约数")
    private Integer reserve_cnt;

    @ExcelProperty(value = "复诊数")
    private Integer consult_cnt;

    @ExcelProperty(value = "患者满意度")
    private String patient_satisficing;

}
