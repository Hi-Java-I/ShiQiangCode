package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.DictTypeDTO;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/8
 * Time: 9:50
 * @author Administrator
 */
@Data
@Valid
public class DataConfigDetailRequest implements Serializable {
    /**
     * 配置id集合
     */
    @Size(min = 1,message = "医院、科室或者医生至少需要勾选一个")
    private List<Long> configId;

    /**
     * 科室id集合
     */
    private List<Long> departmentId;

    /**
     * 选中的驾驶舱类型
     */
    @Size(min = 1,message = "配置驾驶舱至少要勾选一项")
    private List<Integer> cockpitsList;

    /**
     * 0:数值  1:百分比
     */
    @NotNull(message = "数据类型不能为空")
    private Integer dataType;

    /**
     * 配置的类型列表
     */
    @Size(min = 1,message = "配置的类型至少要勾选一项")
    private List<DictTypeDTO> dictTypeConfigList;
}
