package com.drstrong.health.order.model.request;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * @author huangpeng
 * @description DoctorInfoRequest
 * @since 2024/4/7
 */
@Data
public class DoctorQueryRequest implements Serializable {

    private static final long serialVersionUID = 8962037641081857717L;

    private Set<Long> doctorIds;

    private Long doctorId;

    private String name;
}
