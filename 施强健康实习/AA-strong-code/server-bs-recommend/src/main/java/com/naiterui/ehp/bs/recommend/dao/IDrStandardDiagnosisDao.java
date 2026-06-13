package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IDrStandardDiagnosisDao extends IEntityDao<DrStandardDiagnosis,Long> {

    DrStandardDiagnosis findById(Long id);

    List<DrStandardDiagnosis> findByIds(Set<Long> idSet);

    List<DrStandardDiagnosis> findByNames(List<String> nameList);

    long findIdByName(String name);

    /**
     * 分页查询标准诊断
     *
     * @param page
     * @param num
     *
     * @return
     */
    Page<DrStandardDiagnosis> findByPage(int page, int num);

    /**
     * 分页查询老数据
     *
     * @author liuqiuyi
     * @date 2023/5/17 17:13
     */
    Page<DrStandardDiagnosis> findOldDataByPage(int page, int num);

    /**
     * 根据版本号查询最新的西医诊断
     * @return
     */
    List<DrStandardDiagnosis> queryByDataVersion(Integer dataVersion);

    /**
     * 查询全部诊断名(共3.1万)
     * @return
     */
    List<String> getAllNames();

    /**
     * 根据名称查询最新的诊断信息
     *
     * @param nameList
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    List<DrStandardDiagnosis> queryLatestDiagnosisByName(Set<String> nameList, Integer dataVersion);

    /**
     * 根据名称查询所有的诊断，不区分新老版本的数据
     *
     * @author liuqiuyi
     * @date 2023/5/25 1:36
     */
    List<DrStandardDiagnosis> queryAllByName(Set<String> nameList);

    /**
     * 根据ID查询所有的诊断，查最新的
     *
     * @param idList
     * @return
     */
    Map<Long, DiagnosisVO> queryDiagnosisMapByIdList(List<Long> idList);
}