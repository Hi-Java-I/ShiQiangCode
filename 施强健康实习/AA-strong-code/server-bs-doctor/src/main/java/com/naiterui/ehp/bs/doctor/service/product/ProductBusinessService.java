package com.naiterui.ehp.bs.doctor.service.product;

import java.util.Set;

/**
 * 医生端这边对商品相关的操作
 *
 * @author liuqiuyi
 * @date 2023/4/25 11:53
 */
public interface ProductBusinessService {

    Set<Long> checkSkuProhibitAreaByDoctorId(Long doctorId, Long ucDoctorId, Set<Long> skuIds);
}
