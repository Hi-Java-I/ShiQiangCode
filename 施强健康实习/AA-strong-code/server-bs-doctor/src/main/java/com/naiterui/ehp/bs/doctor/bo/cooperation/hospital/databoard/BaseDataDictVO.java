package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/2
 * Time: 9:35
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseDataDictVO implements Serializable {

    /**
     * 字典编码
      */
   private String dictCode;

    /**
     * 字段名称
     */
   private String dictName;
}
