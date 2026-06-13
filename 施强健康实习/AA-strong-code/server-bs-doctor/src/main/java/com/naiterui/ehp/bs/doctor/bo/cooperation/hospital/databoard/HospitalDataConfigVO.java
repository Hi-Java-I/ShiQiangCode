package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 9:42
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalDataConfigVO implements Serializable {

    /**
     * 配置Id
     */
    private Long configId;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;

}
