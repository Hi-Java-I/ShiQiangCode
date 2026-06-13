package com.naiterui.ehp.bs.emr.dao.mongo;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Auther: lw
 * @Date: 2020/9/12
 * @Description:
 */
@Repository
public class PatientDiseaseDao extends MongoBaseDao {
    private static final String COLLECTION_NAME = "patient_disease";

    @Autowired
    private MongoTemplate emrTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return emrTemplate;
    }

    /**
     * 调用患者发送病情最新一条
     * DrRecordDao.getPatientSendLateCase()
     *
     * @param doctorId
     * @param patientId
     * @return
     * @Author lichaopi
     * @Date 2018年5月29日
     * @since 1.0.0
     */
    public PatientDisease getPatientSendLateCase(Long doctorId, Long patientId) {
        Criteria criteria = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId);
        Query query = Query.query(criteria).with(new Sort(new Sort.Order(Sort.Direction.DESC, "createAt"))).limit(1);
        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return new PatientDisease();
    }

    public PatientDisease getPatientSendLateCaseByUcId(Long ucPatientId, Long ucDoctorId) {
        Criteria criteria = Criteria.where("ucPatientId").is(ucPatientId).and("ucDoctorId").is(ucDoctorId);
        Query query = Query.query(criteria).with(new Sort(new Sort.Order(Sort.Direction.DESC, "createAt"))).limit(1);
        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return new PatientDisease();
    }

    /**
     * 根据患者id查询所有线下病历
     *
     * @param paitentId
     * @return
     */
    public List<PatientDisease> getPatientDiseaseListByPaitentIdAndDoctorId(Long paitentId, Long doctorId) {
        Criteria criteria = Criteria.where("doctorId").is(doctorId).and("patientId").is(paitentId);
        Query query = Query.query(criteria);
        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list;
        }
        return new ArrayList<>();
    }

    public List<PatientDisease> getPatientDiseaseListByPaitentIdAndDoctorId(Long paitentId, Long doctorId, Long patientProfileId) {
        Criteria criteria = Criteria.where("doctorId").is(doctorId).and("patientId").is(paitentId).and("patientProfileId").is(patientProfileId);
        Query query = Query.query(criteria);
        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list;
        }
        return new ArrayList<>();
    }


    /**
     * 根据诊断类型，诊断id和患者id筛选符合条件的记录
     *
     * @param diagnosisType
     * @param diagnosisId
     * @param patientIds
     * @return
     */
    public List<PatientDisease> getPatientDiseaseList(Integer diagnosisType, Long diagnosisId, List<Long> patientIds) {
        Criteria criteria = Criteria.where("patientId").in(patientIds)
                .and("diagnosisList.diagnosisType").is(diagnosisType)
                .and("diagnosisList.diagnosisId").is(diagnosisId);
        Query query = Query.query(criteria);
        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (list != null && !list.isEmpty()) {
            return list;
        }
        return new ArrayList<>();
    }

    /**
     * 获取医生的线下病历已建档的患者
     */
    public List<PatientDisease> getPatientIdArchiveByDoctorId(Long doctorId) {
        Criteria criteria = Criteria.where("doctorId").is(doctorId)
                .and("prescriptionInfo.beginTime").exists(Boolean.TRUE);
        Query query = Query.query(criteria);
        List<PatientDisease> patientDiseaseList = super.find(query, PatientDisease.class, COLLECTION_NAME);
        if (CollUtil.isEmpty(patientDiseaseList)) {
            patientDiseaseList = new ArrayList<>();
        }
        return patientDiseaseList;
    }

    public List<PatientDisease> getFixPatientDisease(LocalDateTime starTime,LocalDateTime endTime, List<String> ids, Integer page, Integer pageSize) {
        Criteria criteria = new Criteria();
        if (starTime != null && endTime != null) {
            criteria.and("createAt").gte(starTime).lte(endTime);
        }
        if (Objects.nonNull(ids)){
            criteria.and("id").in(ids);
        }
        criteria.andOperator(
                Criteria.where("diagnosisList").exists(true).not().size(0),
                new Criteria().orOperator(
                        Criteria.where("diagnosisList.diagnosisType").is(0),
                        Criteria.where("diagnosisList.diagnosisType").is(1),
                        Criteria.where("diagnosisList.diagnosisType").is(2)
                )
        );

        Sort sort = Sort.by(Sort.Direction.DESC, "createAt");

        Query query = new Query(criteria);

        if (page!=null && pageSize!=null){
            PageRequest pageRequest = PageRequest.of(page, pageSize, sort);
            query.with(pageRequest);
        }
        query.fields().include("_id").include("diagnosisList");

        List<PatientDisease> list = super.find(query, PatientDisease.class, COLLECTION_NAME);

        if (list != null && !list.isEmpty()) {
            return list;
        }
        return new ArrayList<>();
    }

    public void batchUpdateDiagnosisList(List<PatientDisease> patientDiseaseList) {
        BulkOperations bulkOperations = emrTemplate.bulkOps(BulkOperations.BulkMode.ORDERED, PatientDisease.class);

        for (PatientDisease patientDisease : patientDiseaseList) {
            Query query = Query.query(Criteria.where("id").is(patientDisease.getId()));
            Update update = Update.update("diagnosisList", patientDisease.getDiagnosisList());

            bulkOperations.updateOne(query, update);
        }

        bulkOperations.execute();
    }

    public List<PatientDisease> selectByPatientDiseaseRequest(PatientDiseaseRequest patientDiseaseRequest){

        List<PatientDisease> patientDiseaseList;

        Criteria criteria = new Criteria();

        if (Objects.nonNull(patientDiseaseRequest.getUcPatientId())){
            criteria.and("ucPatientId").is(patientDiseaseRequest.getUcPatientId());
        }
        if (Objects.nonNull(patientDiseaseRequest.getPatientId())){
            criteria.and("patientId").is(patientDiseaseRequest.getPatientId());
        }
        if (CollUtil.isNotEmpty(patientDiseaseRequest.getUcPatientIdList())){
            criteria.and("ucPatientId").in(patientDiseaseRequest.getUcPatientIdList());
        }
        if (Objects.nonNull(patientDiseaseRequest.getUcDoctorId())) {
            criteria.and("ucDoctorId").is(patientDiseaseRequest.getUcDoctorId());
        }

        if (Objects.nonNull(patientDiseaseRequest.getUploaderType())) {
            criteria.and("uploaderType").is(patientDiseaseRequest.getUploaderType());
        }

        if (Objects.nonNull(patientDiseaseRequest.getUploader())) {
            criteria.and("uploader").is(patientDiseaseRequest.getUploader());
        }

        if (Objects.nonNull(patientDiseaseRequest.getUploaderId())) {
            criteria.and("uploaderId").is(patientDiseaseRequest.getUploaderId());
        }

        if (Objects.nonNull(patientDiseaseRequest.getOperateType())) {
            criteria.and("operateType").is(patientDiseaseRequest.getOperateType());
        }

        if (Objects.nonNull(patientDiseaseRequest.getCreateAtFrom()) && Objects.nonNull(patientDiseaseRequest.getCreateAtTo()) ) {
            criteria.and("createAt").gte(patientDiseaseRequest.getCreateAtFrom()).lte(patientDiseaseRequest.getCreateAtTo());
        }

        if (Objects.nonNull(patientDiseaseRequest.getRequireFollowWorkOrderId())){
            criteria.and("requireFollowWorkOrderId").is(patientDiseaseRequest.getRequireFollowWorkOrderId());
        }

        Query query = Query.query(criteria);

        patientDiseaseList = super.find(query, PatientDisease.class, COLLECTION_NAME);

        return patientDiseaseList;
    }

    /**
     * 根据医生id和患者id查询患者的线下病历
     */
    public List<PatientDisease> queryDiagnosisByIdAndCreateTime(Long ucDoctorId, Long ucPatientId) {
        Criteria criteria = Criteria.where("ucDoctorId").is(ucDoctorId).and("ucPatientId").is(ucPatientId);
        Query query = Query.query(criteria).with(Sort.by(Sort.Order.desc("_id")));
        query.fields().include("diagnosisList").include("createAt").include("_id");
        return super.find(query, PatientDisease.class, COLLECTION_NAME);
    }
}