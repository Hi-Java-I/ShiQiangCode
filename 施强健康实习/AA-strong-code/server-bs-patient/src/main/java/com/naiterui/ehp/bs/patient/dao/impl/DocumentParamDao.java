package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientDocumentParam;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDocumentParamDao;
import com.naiterui.ehp.bs.patient.vo.parameters.ParamVO;

/**
 * 患者档案持久化实现
 * @see DefaultBaseDaoImpl，IDocumentParamDao

 * @version 2015年6月24日 下午3:46:28 by Amber
 */
@Repository
public class DocumentParamDao extends DefaultBaseDaoImpl<PatientDocumentParam,Long> implements IDocumentParamDao {

    @Override
    public Map<Integer, List<ParamVO>> getDocumentParams() {
        String hql = "from PatientDocumentParam";
        List<PatientDocumentParam> result = super.find(hql, new Object[] {});
        Map<Integer, List<ParamVO>> resultMap = new HashMap<>();
        if (result.size() > 0) {
            // 分组
            for (PatientDocumentParam param : result) {
                ParamVO paramVo = new ParamVO();
                paramVo.setId(param.getId().intValue());
                paramVo.setName(param.getName());
                List<ParamVO> values = resultMap.get(param.getType());
                if (values == null) {
                    values = new ArrayList<>();
                    values.add(paramVo);
                    resultMap.put(param.getType(), values);
                } else {
                    values.add(paramVo);
                }
            }
        }
        return resultMap;
    }

}
