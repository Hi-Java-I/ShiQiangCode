/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;

import java.util.List;
import java.util.Set;

/**
 * 中医诊断表数据操作
 */
public interface IChineseDiagnosisDao extends IEntityDao<ChineseDiagnosis,Long> {

    List<ChineseDiagnosis> findByNames(List<String> nameList);

    List<ChineseDiagnosis> findByIds(Set<Long> idSet);
    
    /**
     * 分页查询中医诊断
     *
     * @param page
     * @param num
     *
     * @return
     */
    Page<ChineseDiagnosis> findByPage(int page, int num);

    List<ChineseDiagnosis> findByCode(String code);

    List<ChineseDiagnosis> findAll();

    /**
     * 新版诊断名称查询
     * @param nameList
     * @return
     */
    List<ChineseDiagnosis> findByGb21DiagnosisNames(List<String> nameList);
}
