package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import lombok.Data;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 17:30
 * @author Administrator
 */
@Data
public class DictTypeDTO implements Serializable {

    /**
     * 数据字典编码
     */
    private String dictCode;

    /**
     * 字典数值
     */
    private Long configValue;
}
