package com.naiterui.ehp.bs.emr.repository.mysql;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.core.BaseJpaRepository;
import com.naiterui.ehp.bs.emr.entity.mysql.EmrRecordTemplate;

/**
 * 病历模板dao
 *
 * @author yingsu
 * @date 2018/11/20 11:04
 * @since 1.0.0
 */
@Repository
public interface IEmrRecordTemplateRepository extends BaseJpaRepository<EmrRecordTemplate, Long> {
}
