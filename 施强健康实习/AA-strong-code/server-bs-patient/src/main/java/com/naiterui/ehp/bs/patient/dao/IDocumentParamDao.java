package com.naiterui.ehp.bs.patient.dao;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.PatientDocumentParam;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.vo.parameters.ParamVO;

/**
 * 档案参数持久化接口
 * @see <接口/父类>
 * @author Amber E-mail:E-mail地址
 * @version 2015年6月24日 下午3:42:16 by Amber
 */
public interface IDocumentParamDao extends IEntityDao<PatientDocumentParam,Long> {

    /**
     * 分组获取档案参数
     * @return Map<Integer,PatientDocumentParam> <档案参数分组>
     * @History 2015年6月24日 下午3:48:22 by Amber
     */
    Map<Integer, List<ParamVO>> getDocumentParams();

}
