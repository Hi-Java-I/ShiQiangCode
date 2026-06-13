package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/5
 * Time: 9:12
 * @author Administrator
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataConfigRequest implements Serializable {

    /**
     * 配置id
     */
    @NotNull(message = "配置id不能为空")
    private Long configId;

    /**
     * 科室id
     */
    private Long departmentId;
}
