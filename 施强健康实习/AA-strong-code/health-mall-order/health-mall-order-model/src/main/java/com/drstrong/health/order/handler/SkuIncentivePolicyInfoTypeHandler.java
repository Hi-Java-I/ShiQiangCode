package com.drstrong.health.order.handler;

import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @author huangpeng
 * @description SkuIncentivePolicyInfoTypeHandler
 * @since 2023/12/4
 */
@MappedTypes(List.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class SkuIncentivePolicyInfoTypeHandler extends BaseTypeHandler<List<OrderItemDO.SkuIncentivePolicyInfo>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<OrderItemDO.SkuIncentivePolicyInfo> parameter, JdbcType jdbcType) throws SQLException {
        try {
            ps.setString(i, objectMapper.writeValueAsString(parameter));
        } catch (JsonProcessingException e) {
            throw new SQLException("Error converting object to JSON", e);
        }
    }

    @Override
    public List<OrderItemDO.SkuIncentivePolicyInfo> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return fromJson(rs.getString(columnName));
    }

    @Override
    public List<OrderItemDO.SkuIncentivePolicyInfo> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return fromJson(rs.getString(columnIndex));
    }

    @Override
    public List<OrderItemDO.SkuIncentivePolicyInfo> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return fromJson(cs.getString(columnIndex));
    }

    private static List<OrderItemDO.SkuIncentivePolicyInfo> fromJson(String json) throws SQLException {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<OrderItemDO.SkuIncentivePolicyInfo>>() {
            });
        } catch (IOException e) {
            throw new SQLException("Error converting JSON to object", e);
        }
    }
}