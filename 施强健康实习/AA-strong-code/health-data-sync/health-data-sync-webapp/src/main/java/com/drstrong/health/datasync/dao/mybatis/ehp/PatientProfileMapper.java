package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.PatientProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
@DS(DsName.EHP)
public interface PatientProfileMapper extends BaseMapper<PatientProfile> {


    Long countExistingUserIds();

    /**
     * 分页查询已存在的就诊人用户ID
     */
    @Select("SELECT uc_patient_id FROM patient_profile WHERE relation = 0 AND del_flag = 0 LIMIT #{offset}, #{limit}")
    List<Long> selectExistingUserIds(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据用户ID列表查询就诊人数量
     */
    @Select("<script>" +
            "SELECT uc_patient_id FROM patient_profile " +
            "WHERE uc_patient_id IN " +
            "<foreach item='item' index='index' collection='userIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            "AND relation = 0 AND del_flag = 0" +
            "</script>")
    List<Long> selectExistingUserIdsByUserIds(@Param("userIds") List<Long> userIds);


    int initPatientProfileBusiness(String tableNamem, String field);

    int initPatientProfileBusinessBatch(@Param("tableName") String tableName,
                                        @Param("field") String field,
                                        @Param("lastId") Long lastId,
                                        @Param("batchSize") int batchSize);

    int initPatientProfileBusinessProfileId(@Param("tableName") String tableName,
                                            @Param("field") String field,
                                            @Param("batchSize") int batchSize);

    int initProfileIdWithoutChangedBy(@Param("tableName") String tableName,
                                      @Param("field") String field,
                                      @Param("batchSize") int batchSize);

    Long selectMaxIdByTableName(@Param("tableName") String tableName);

    int selectUninitializedBusinessCount(@Param("tableName") String tableName, @Param("field") String field);

    int selectInitializedBusinessCount(@Param("tableName") String tableName);

    int selectUninitializedActivityProjectScaleRecordCount();

    int selectInitializedActivityProjectScaleRecordCount();

    int selectUninitializedRemarkInfoCount();

    int selectInitializedRemarkInfoCount();

    int initActivityProjectScaleRecordBatch(Long lastId, int batchSize);

    int initActivityProjectScaleRecordProfileId(@Param("batchSize") Integer batchSize);

    int initRemarkInfoBatch(Long lastId, int batchSize);

    int initRemarkInfoProfileId(@Param("batchSize") Integer batchSize);

    int countUninitializedBusiness(@Param("tableName") String tableName, @Param("field") String field);

    int countInitializedBusiness(@Param("tableName") String tableName, @Param("field") String field);

    int countUninitializedRemarkInfo();

    int countInitializedRemarkInfo();

    int initActivityProjectScaleRecordProfileIdByIds(@Param("toUpdateIds") List<Long> toUpdateIds);

    int initProfileIdWithoutChangedByByIds(@Param("tableName") String tableName, @Param("field") String field, @Param("toUpdateIds") List<Long> toUpdateIds);

    int initPatientProfileBusinessProfileIdByIds(@Param("tableName") String tableName, @Param("field") String field, @Param("toUpdateIds") List<Long> toUpdateIds);

    List<Long> selectBusinessIds(@Param("tableName") String tableName, @Param("field") String field, @Param("maxSelectIdSize") Integer maxSelectIdSize);

    List<Long> selectRemarkInfoBusinessIds(@Param("tableName") String tableName, @Param("field") String field, @Param("maxSelectIdSize") Integer maxSelectIdSize);

}
