package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bs.recommend.enums.DiagnosisEnum;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.dao.IDrStandardDiagnosisDao;

@Repository
public class DrStandardDiagnosisDaoImpl extends DefaultBaseDaoImpl<DrStandardDiagnosis, Long> implements IDrStandardDiagnosisDao {

    @Override
    public DrStandardDiagnosis findById(Long id) {
        String hql = " from DrStandardDiagnosis where id = ? ";
        DrStandardDiagnosis diagnosis = super.findOne(hql, id);
        return diagnosis;
    }

    @Override
    public List<DrStandardDiagnosis> findByIds(Set<Long> idSet) {
        List<DrStandardDiagnosis> list = new ArrayList<>();
        if (idSet == null || idSet.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : idSet) {
            sb.append(id).append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = " from DrStandardDiagnosis where id in (" + sb.toString() + ")";
            list = super.find(hql);
        }
        return list;
    }

    @Override
    public long findIdByName(String name) {
        List<DrStandardDiagnosis> standardDiagnosisList = findByNames(Lists.newArrayList(name));
        return CollectionUtil.isEmpty(standardDiagnosisList) ? 0 : standardDiagnosisList.get(0).getId();
    }

    @Override
    public List<DrStandardDiagnosis> findByNames(List<String> nameList) {
        // 1.先查询最新版本的西医编码
        List<DrStandardDiagnosis> drStandardDiagnosisList = queryLatestDiagnosisByName(Sets.newHashSet(nameList), DiagnosisEnum.WESTERN_DIAGNOSIS_ICD10.getDataVersion());
        if (CollectionUtil.isNotEmpty(drStandardDiagnosisList) && Objects.equals(drStandardDiagnosisList.size(), nameList.size())) {
            return drStandardDiagnosisList;
        }
        // 2.筛选出没有最新诊断的名称,查询老数据，走之前的逻辑
        Set<String> newDiagnosisNameList = drStandardDiagnosisList.stream().map(DrStandardDiagnosis::getName).collect(Collectors.toSet());
        nameList = nameList.stream().filter(oldName -> !newDiagnosisNameList.contains(oldName)).collect(Collectors.toList());

        String buildQueryHql = buildQueryHql(nameList);
        if (StrUtil.isBlank(buildQueryHql)) {
            return Lists.newArrayList();
        }
        String hql = " from DrStandardDiagnosis where name in (" + buildQueryHql + ")";
        List<DrStandardDiagnosis> oldDrStandardDiagnoses = super.find(hql, nameList.toArray());
        // 3.整合新老诊断
        if (CollectionUtil.isNotEmpty(oldDrStandardDiagnoses)) {
            drStandardDiagnosisList.addAll(oldDrStandardDiagnoses);
        }
        return drStandardDiagnosisList;
    }

    private String buildQueryHql(Collection<String> nameList) {
        if (nameList == null || nameList.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nameList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        return sb.toString();
    }

    @Override
    public Page<DrStandardDiagnosis> findByPage(int page, int num) {
        return super.pagedQuery("from DrStandardDiagnosis ", page, num);
    }

    /**
     * 分页查询老数据
     *
     * @param page
     * @param num
     * @author liuqiuyi
     * @date 2023/5/17 17:13
     */
    @Override
    public Page<DrStandardDiagnosis> findOldDataByPage(int page, int num) {
        return super.pagedQuery("from DrStandardDiagnosis where dataVersion = 0", page, num);
    }

    /**
     * 根据版本号查询最新的西医诊断
     *
     * @param dataVersion
     * @return
     */
    @Override
    public List<DrStandardDiagnosis> queryByDataVersion(Integer dataVersion) {
        String hql = " from DrStandardDiagnosis where dataVersion = ?";
        return super.find(hql, dataVersion);
    }

    @Override
    public List<String> getAllNames(){
        String sql = "select name from dr_standard_diagnosis";
        return super.sqlQuery(String.class, sql);
    }

    /**
     * 根据名称查询最新的诊断信息
     *
     * @param nameList
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    @Override
    public List<DrStandardDiagnosis> queryLatestDiagnosisByName(Set<String> nameList, Integer dataVersion) {
        String queryHql = buildQueryHql(nameList);
        if (StrUtil.isBlank(queryHql)) {
            return Lists.newArrayList();
        }
        String hql = " from DrStandardDiagnosis where dataVersion = "+ dataVersion +" and name in (" + queryHql + ")";
        return super.find(hql,  nameList.toArray());
    }

    /**
     * 根据名称查询所有的诊断，不区分新老版本的数据
     *
     * @author liuqiuyi
     * @date 2023/5/25 1:36
     */
    @Override
    public List<DrStandardDiagnosis> queryAllByName(Set<String> nameList) {
        String queryHql = buildQueryHql(nameList);
        if (StrUtil.isBlank(queryHql)) {
            return Lists.newArrayList();
        }
        String hql = " from DrStandardDiagnosis where name in (" + queryHql + ")";
        return super.find(hql,  nameList.toArray());
    }

    @Override
    public Map<Long, DiagnosisVO> queryDiagnosisMapByIdList(List<Long> idList) {
        // 1. 参数校验
        if (CollectionUtil.isEmpty(idList)) {
            return Collections.emptyMap();
        }

        // 2. 构建带占位符的HQL
        String placeholders = buildQueryPlaceholders(idList.size());

        // 3. 创建参数数组（注意转换为Object类型）
        Object[] params = idList.toArray();

        // 4. 执行查询
        String hql = "FROM DrStandardDiagnosis WHERE id IN (" + placeholders + ")";
        List<DrStandardDiagnosis> entities = super.find(hql, params);

        // 5. 转换为VO并生成Map
        return entities.stream()
                .collect(Collectors.toMap(
                        DrStandardDiagnosis::getId,
                        this::convertToDiagnosisVO
                ));
    }

    private String buildQueryPlaceholders(int size) {
        return String.join(",", Collections.nCopies(size, "?"));
    }

    private com.drstrong.health.common.vo.recom.DiagnosisVO convertToDiagnosisVO(DrStandardDiagnosis entity) {
        return new com.drstrong.health.common.vo.recom.DiagnosisVO(entity.getId(), entity.getName(), "", "", com.drstrong.health.common.vo.recom.DiagnosisVO.DIAGNOSIS);
    }
}