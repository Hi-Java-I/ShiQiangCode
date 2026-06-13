package com.drstrong.health.message.tccc.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author chengliangliang
 */
@Data
public class TcccUserSeatDeleteRequest implements Serializable {
    /**
     * 根据erpId集合删除对应的虚拟坐席数据
     */
    @Size(min = 1, message = "erpId集合至少包含一个元素")
    private List<String> erpIdList;

    /**
     * 坐席类型：3:销售bd 4:医生助手
     */
    @NotNull(message = "坐席类型不能为空")
    private Integer seatType;
}
