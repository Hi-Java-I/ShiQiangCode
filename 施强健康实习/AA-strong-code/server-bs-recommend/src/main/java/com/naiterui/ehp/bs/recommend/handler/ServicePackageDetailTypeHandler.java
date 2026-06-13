package com.naiterui.ehp.bs.recommend.handler;

import com.drstrong.health.product.handler.mybatis.JacksonToListTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceServicePolicyEntity;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.util.List;

/**
 * @author zhangzhenwu
 * @date 2025/01/13
 */
@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes({List.class})
public class ServicePackageDetailTypeHandler extends JacksonToListTypeHandler<PrescriptionInstanceServicePolicyEntity.ServicePackageDetail> {
    @Override
    protected TypeReference<List<PrescriptionInstanceServicePolicyEntity.ServicePackageDetail>> specificType() {
        return new TypeReference<List<PrescriptionInstanceServicePolicyEntity.ServicePackageDetail>>() {
        };
    }
}
