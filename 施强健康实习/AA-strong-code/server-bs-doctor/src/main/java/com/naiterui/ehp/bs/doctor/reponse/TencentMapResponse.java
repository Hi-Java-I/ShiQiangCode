package com.naiterui.ehp.bs.doctor.reponse;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 15:51
 */
@Data
public class TencentMapResponse {
    public Integer count;
    public List<TencentMapAddressInfo> data;
    public String message;
    public String request_id;
    public Integer status;
}
