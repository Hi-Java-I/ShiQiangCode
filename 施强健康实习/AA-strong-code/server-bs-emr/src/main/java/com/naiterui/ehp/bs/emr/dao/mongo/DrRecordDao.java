package com.naiterui.ehp.bs.emr.dao.mongo;

import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Deprecated
@Repository
public class DrRecordDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "medical_record";

    @Autowired
    private MongoTemplate emrTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.emrTemplate;
    }

    /**
     * 调用患者最近发送本人病历
     * DrRecordDao.getPatientSendLateCase()
     * @param doctorId
     * @param patientId
     * @return
     * @Author lichaopi
     * @Date 2018年5月29日
     * @since 1.0.0
     */
    public MedicalRecord getPatientSendLateCase(Long doctorId, Long patientId) {
        Criteria c3 = new Criteria().orOperator(Criteria.where("caseType").is(MedicalRecord.CASETYPE_PATIENTRECORD),
                Criteria.where("caseType").is(MedicalRecord.CASETYPE_CONSULT));
        Criteria criteria = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId).and("relation")
                                    .is(MedicalRecord.ERelation.RELATION_ONESELF.getValue());
        criteria.andOperator(c3);

        Query query = Query.query(criteria).with(new Sort(new Sort.Order(Direction.DESC, "createAt"))).limit(1);
        List<MedicalRecord> list = super.find(query, MedicalRecord.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    /**
     * 病历列表
     * DrRecordDao.queryMedicalRecordList()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @param pageSize
     * @param list
     * @return
     */
    public List<MedicalRecord> queryMedicalRecordList(Long doctorId, Long patientId, Integer page, Integer pageSize, Integer relation, List<Integer> list) {
        Criteria c = this.getCriteriaCondition(doctorId, patientId, relation,list);

        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }

    public List<MedicalRecord> queryMedicalRecordListByCaseType(Long doctorId, Long patientId, Integer page, Integer pageSize, Integer caseType) {
        Criteria c = this.getCriteriaConditionByCaseType(doctorId, patientId, caseType);
        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }


    public List<MedicalRecord> queryMedicalRecordListPatientMerge(Long doctorId, Long ucPatientId, Integer page, Integer pageSize, Integer caseType) {
        Criteria c = this.getCriteriaConditionPatientMerge(doctorId, ucPatientId, caseType);
        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }

    public List<MedicalRecord> queryFirstMedicalRecordByChineseMedicine(Long doctorId, Long patientId, Integer page, Integer pageSize, Integer relation, Integer ifChinese) {
        Criteria c = this.getCriteriaConditionIfChinese(doctorId, patientId, ifChinese);
        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }

    public List<MedicalRecord> queryFirstMedicalRecordByChineseMedicinePatientMerge(Long doctorId, Long patientId, Integer page, Integer pageSize, Integer relation, Integer ifChinese) {
        Criteria c = this.getCriteriaConditionIfChinesePatientMerge(doctorId, patientId, ifChinese);
        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }

    /**
     * 拷贝之前的查询语句，只去除了 ifChinese 参数
     */
    public List<MedicalRecord> queryFirstMedicalRecordByPatientMerge(Long doctorId, Long patientId, Integer page, Integer pageSize) {
        Criteria c1 = Criteria.where("doctorId").is(doctorId).and("ucPatientId").is(patientId)
                .and("temporary")
                .ne(MedicalRecord.TEMPORARY_YES)
                .and("available")
                .ne(MedicalRecord.AVAILABLE_YES)
                .and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD);
        Criteria c = new Criteria().orOperator(c1);
        return super.queryByPage(COLLECTION_NAME, MedicalRecord.class, c, page, pageSize, "desc", "createAt");
    }

    /**
     * 病例数量
     * DrRecordDao.queryCount()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @return
     */
    public Long queryCount(Long doctorId, Long patientId, Integer relation) {
        List<Integer> list = new ArrayList<>();
        Criteria c = this.getCriteriaCondition(doctorId, patientId, relation, list);
        Query query = new Query();
        query.addCriteria(c);
        return super.queryCount(query, COLLECTION_NAME);
    }

    public Long queryCountByCaseType(Long doctorId, Long patientId, Integer caseType) {
        Criteria c = this.getCriteriaConditionByCaseType(doctorId, patientId, caseType);
        Query query = new Query();
        query.addCriteria(c);
        return super.queryCount(query, COLLECTION_NAME);
    }

    public Long queryCountPatientMerge(Long doctorId, Long ucPatientId, Integer caseType) {
        Criteria c = this.getCriteriaConditionPatientMerge(doctorId, ucPatientId, caseType);
        Query query = new Query();
        query.addCriteria(c);
        return super.queryCount(query, COLLECTION_NAME);
    }


    /**
     * 获取查询条件
     * DrRecordDao.getCriteriaCondition()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @param relation
     * @param list
     * @return
     */
    private Criteria getCriteriaCondition(Long doctorId, Long patientId, Integer relation, List<Integer> list) {
        Criteria c;
        // 全部关系
        if (relation == null) {
            Criteria c1 = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId)
                                  .and("temporary")
                                  .ne(MedicalRecord.TEMPORARY_YES)
                                  .and("available")
                                  .ne(MedicalRecord.AVAILABLE_YES);
            c1= filter(c1,list);
            c = new Criteria().orOperator(c1);
        } else if (relation.intValue() == MedicalRecord.ERelation.RELATION_ONESELF.getValue().intValue()) {
            Criteria c1 = Criteria.where("doctorId").is(doctorId)
                                  .and("patientId").is(patientId)
                                  .and("relation").is(relation)
                                  .and("temporary").ne(MedicalRecord.TEMPORARY_YES)
                                  .and("available").ne(MedicalRecord.AVAILABLE_YES);
            c1= filter(c1,list);
            c = new Criteria().orOperator(c1);
        } else {
            c = Criteria.where("doctorId").is(doctorId)
                        .and("patientId").is(patientId)
                        .and("relation").is(relation)
                        .and("temporary").ne(MedicalRecord.TEMPORARY_YES)
                        .and("available").ne(MedicalRecord.AVAILABLE_YES);
            c= filter(c,list);
        }
        return c;
    }

    /**
     * 增加处方病历过滤
     * @param c1
     * @param list
     * @return
     */
    private Criteria filter(Criteria c1, List<Integer> list) {
        if(CollectionUtils.isNotEmpty(list)){
            c1.and("caseType").in(list);
        }
        return c1;
    }


    /**
     * 【2.1.9】病历处方分开展示
     * @param doctorId
     * @param patientId
     * @param relation
     * @param caseType 2-处方 4-病历
     * @return
     */
    private Criteria getCriteriaConditionByCaseType(Long doctorId, Long patientId, Integer caseType) {
        // 全部关系
        Criteria c = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId)
                .and("temporary")
                .ne(MedicalRecord.TEMPORARY_YES)
                .and("available")
                .ne(MedicalRecord.AVAILABLE_YES)
                .and("caseType")
                .ne(caseType);
        return c;
    }

    /**
     * 【2.2.0】患者账号合并
     * @param doctorId
     * @param ucPatientId
     * @param caseType
     * @return
     */
    private Criteria getCriteriaConditionPatientMerge(Long doctorId, Long ucPatientId, Integer caseType) {
        Criteria c = Criteria.where("doctorId").is(doctorId).and("ucPatientId").is(ucPatientId)
                .and("temporary")
                .ne(MedicalRecord.TEMPORARY_YES)
                .and("available")
                .ne(MedicalRecord.AVAILABLE_YES)
                .and("caseType")
//                .ne(caseType);
                .is(caseType);
        return c;
    }



    private Criteria getCriteriaConditionIfChinese(Long doctorId, Long patientId, Integer ifChinese) {
        Criteria c1;
        if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese)) {
            c1 = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId)
                    .and("temporary")
                    .ne(MedicalRecord.TEMPORARY_YES)
                    .and("available")
                    .ne(MedicalRecord.AVAILABLE_YES)
                    .and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD)
                    .and("chineseMedicine").is(MedicalRecord.CHINESE_MEDICINE);
        } else {
            c1 = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId)
                    .and("temporary")
                    .ne(MedicalRecord.TEMPORARY_YES)
                    .and("available")
                    .ne(MedicalRecord.AVAILABLE_YES)
                    .and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD)
                    .and("chineseMedicine").ne(MedicalRecord.CHINESE_MEDICINE);
        }
        return new Criteria().orOperator(c1);
    }


    private Criteria getCriteriaConditionIfChinesePatientMerge(Long doctorId, Long ucPatientId, Integer ifChinese) {
        Criteria c1;
        if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese)) {
            c1 = Criteria.where("doctorId").is(doctorId).and("ucPatientId").is(ucPatientId)
                    .and("temporary")
                    .ne(MedicalRecord.TEMPORARY_YES)
                    .and("available")
                    .ne(MedicalRecord.AVAILABLE_YES)
                    .and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD)
                    .and("chineseMedicine").is(MedicalRecord.CHINESE_MEDICINE);
        } else {
            c1 = Criteria.where("doctorId").is(doctorId).and("ucPatientId").is(ucPatientId)
                    .and("temporary")
                    .ne(MedicalRecord.TEMPORARY_YES)
                    .and("available")
                    .ne(MedicalRecord.AVAILABLE_YES)
                    .and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD)
                    .and("chineseMedicine").ne(MedicalRecord.CHINESE_MEDICINE);
        }
        return new Criteria().orOperator(c1);
    }

    /**
     * 查询患者最近病历（医生填写或患者发送）
     * DrRecordDao.getPtOrDrSendLateCase()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @return
     */
    public MedicalRecord getPtOrDrSendLateCase(Long doctorId, Long patientId, Integer relation,Integer num) {
        if(num == null){
            num = 1;
        }
        Criteria c1 = Criteria.where("caseType").is(MedicalRecord.CASETYPE_PATIENTRECORD);
        Criteria c2 = Criteria.where("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD);
        Criteria c3 = Criteria.where("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM).and("temporary").ne(MedicalRecord.TEMPORARY_YES);
        Criteria c0 = Criteria.where("caseType").is(MedicalRecord.CASETYPE_CONSULT);
        Criteria c4 = new Criteria().orOperator(c1, c2, c3, c0);
        Criteria c5;
        if (relation != null) {
            c5 = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId).and("relation").is(relation).andOperator(c4);
        } else {
            c5 = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId).andOperator(c4);
        }

        Query query = Query.query(c5).with(new Sort(new Sort.Order(Direction.DESC, "createAt"))).limit(num);
        List<MedicalRecord> list = super.find(query, MedicalRecord.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    /**
     * 获取指定时间内的患者医嘱提醒信息
     * DrRecordDao.getRevisitInfoList()

     * @Date 2018年6月28日
     * @since 2.19
     * @param doctorId
     * @param patientId
     * @param startTime
     * @param endTime
     * @return
     */
    public List<MedicalRecord> getRevisitInfoList(Long doctorId, Long patientId, Date startTime, Date endTime) {
        Criteria criteria = Criteria.where("patientId").is(patientId).and("doctorId").is(doctorId);
        if (startTime != null && endTime == null) {
            criteria.and("recordDoctor.revisitDate").gte(startTime);
        } else if (startTime == null && endTime != null) {
            criteria.and("recordDoctor.revisitDate").lte(endTime);
        } else if (startTime != null) {
            criteria.andOperator(Criteria.where("recordDoctor.revisitDate").gte(startTime), Criteria.where("recordDoctor.revisitDate").lte(endTime));
        }
        Query query = new Query();
        query.addCriteria(criteria);
        return super.find(query, MedicalRecord.class, COLLECTION_NAME);
    }

    /**
     * 根据推荐id列表查询病历列表
     * DrRecordDao.getRecordListByRecomIdList()
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     * @param recomIdList
     * @return
     */
    public List<MedicalRecord> getRecordListByRecomIdList(List<Long> recomIdList) {
        List<MedicalRecord> mrList = null;
        if (recomIdList != null && !recomIdList.isEmpty()) {
            Criteria c = Criteria.where("recordDoctor.recom.recommendId").in(recomIdList);
            Query query = new Query();
            query.addCriteria(c);
            mrList = super.find(query, MedicalRecord.class, COLLECTION_NAME);
        }
        return mrList;
    }

}
