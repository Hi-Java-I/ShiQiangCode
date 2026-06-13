package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecommendationRelation;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes({PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot.class})
public class PrescriptionRecommendationRelationSnapshotHandler extends AbstractJsonTypeHandler<PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot> {
    @Override
    protected PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot parse(String json) {
        return JSONUtil.toBean(json, PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot.class);
    }

    @Override
    protected String toJson(PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot obj) {
        return JSONUtil.toJsonStr(obj);
    }
}
