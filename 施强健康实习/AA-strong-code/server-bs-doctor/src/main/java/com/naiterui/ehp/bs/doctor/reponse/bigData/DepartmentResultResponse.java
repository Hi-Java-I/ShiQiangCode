package com.naiterui.ehp.bs.doctor.reponse.bigData;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.DepartmentCockpitStatBO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/17
 * Time: 20:09
 * @author Administrator
 */
@Data
@ApiModel("大数据-医生累积数据")
public class DepartmentResultResponse implements Serializable {

    /**
     * 是否调用成功
     */
    public boolean success;

    /**
     * 返回的数据集合
     */
    private List<DepartmentCockpitStatBO> data;
}
