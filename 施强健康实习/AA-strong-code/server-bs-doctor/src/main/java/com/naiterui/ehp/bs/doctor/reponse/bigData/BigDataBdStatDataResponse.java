package com.naiterui.ehp.bs.doctor.reponse.bigData;

import com.naiterui.ehp.bs.doctor.bo.BdSalesBO;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class BigDataBdStatDataResponse implements Serializable {
    /**
     * 是否调用成功
     */
    public boolean success;

    /**
     * 统计销售额
     */
    private List<BdSalesBO> data;
}
