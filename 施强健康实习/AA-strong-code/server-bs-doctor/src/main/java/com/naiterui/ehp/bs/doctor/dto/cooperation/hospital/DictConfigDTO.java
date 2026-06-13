package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 17:41
 * @author Administrator
 */
@Data
public class DictConfigDTO implements Serializable {

    /**
     * 选中的驾驶舱类型 1:医院驾驶舱 2:科室驾驶舱 3:医生驾驶舱
     */
    private List<Integer> cockpitsList;

    /**
     * 0:数值  1:百分比
     */
    private Integer dataType;

    /**
     * 配置的类型列表
     */
    private List<DictTypeDTO> dictTypeConfigList;
}
