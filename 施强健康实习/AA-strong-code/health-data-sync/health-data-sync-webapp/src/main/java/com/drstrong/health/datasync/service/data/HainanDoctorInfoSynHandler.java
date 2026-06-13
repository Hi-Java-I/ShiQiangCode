package com.drstrong.health.datasync.service.data;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.*;
import com.drstrong.health.datasync.model.hainancopy.entity.*;
import com.drstrong.health.datasync.model.hainanehp.entity.*;
import com.drstrong.health.datasync.service.ehp.*;
import com.drstrong.health.datasync.service.hainancopy.*;
import com.drstrong.health.datasync.service.hainanehp.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class HainanDoctorInfoSynHandler {

	@Autowired
	private DoctorService doctorService;

	@Autowired
	private HaiNanCopyDoctorService haiNanCopyDoctorService;

	@Autowired
	private HaiNanDoctorService haiNanDoctorService;


	@Autowired
	private DrHospitalService drHospitalService;

	@Autowired
	private HainanCopyDrHospitalService hainanCopyDrHospitalService;

	@Autowired
	private HainanDrHospitalService hainanDrHospitalService;


	@Autowired
	private DrLicenceService drLicenceService;

	@Autowired
	private HainanCopyDrLicenceService hainanCopyDrLicenceService;

	@Autowired
	private HainanDrLicenceService hainanDrLicenceService;


	@Autowired
	private RecordUserInfoService recordUserInfoService;

	@Autowired
	private HainanCopyRecordUserInfoService hainanCopyRecordUserInfoService;

	@Autowired
	private HainanRecordUserInfoService hainanRecordUserInfoService;


	@Autowired
	private RecordWorkInfoService recordWorkInfoService;

	@Autowired
	private HainanCopyRecordWorkInfoService hainanCopyRecordWorkInfoService;

	@Autowired
	private HainanRecordWorkInfoService hainanRecordWorkInfoService;


	@Autowired
	private DrRecordRelationService drRecordRelationService;

	@Autowired
	private HaiNanCopyDrRecordRelationService haiNanCopyDrRecordRelationService;

	@Autowired
	private HaiNanDrRecordRelationService haiNanDrRecordRelationService;


	/**
	 *  同步以下这些表数据
	 *  record_work_info   user_code关联 DR_893
	 * 	doctor
	 *  dr_hospital    关联doctor.hospital_id
	 * 	record_user_info   		user_id关联doctor.id
	 * 	dr_licence		关联doctor_id
	 * 	dr_record_relation    关联doctor_id
	 * @param doctorIds
	 */
	public void hainanDoctorInfoSyn(Set<Long> doctorIds) {
		log.info("hainanDoctorInfoSyn doctorIds={}", doctorIds);
		long begin = System.currentTimeMillis();
		if (doctorIds.size() == 1 && doctorIds.contains(0L)) {
			List<HaiNanDrRecordRelation> drRecordRelations = haiNanDrRecordRelationService.list(new LambdaQueryWrapper<HaiNanDrRecordRelation>().eq(HaiNanDrRecordRelation::getAgencyId,DrRecordRelation.AGENCY_ID_HAI_NAN));
			List<DrRecordRelation> ehpDrRecordRelations = drRecordRelationService.list(new LambdaQueryWrapper<DrRecordRelation>().eq(DrRecordRelation::getAgencyId,DrRecordRelation.AGENCY_ID_HAI_NAN));
			Set<Long> ehpDoctorIds = Optional.ofNullable(ehpDrRecordRelations).orElse(Collections.emptyList()).stream().map(DrRecordRelation::getDoctorId).collect(Collectors.toSet());
			doctorIds = Optional.ofNullable(drRecordRelations).orElse(Collections.emptyList()).stream().map(HaiNanDrRecordRelation::getDoctorId)
					.filter(ehpDoctorIds::contains)
					.collect(Collectors.toSet());
			log.info("hainanDoctorInfoSyn 重新查询所有线上海南医生后得到 doctorIds={}", doctorIds);
		}

		if (CollectionUtil.isEmpty(doctorIds)) {
			log.error("hainanDoctorInfoSyn 参数异常，doctorIds为空");
			return;
		}
		List<Doctor> doctors = doctorService.listByIds(doctorIds);
		if (CollectionUtil.isEmpty(doctors)) {
			log.error("hainanDoctorInfoSyn 未查询到数据，doctorIds={}", doctorIds);
			return;
		}
		doctorIds = doctors.stream().map(Doctor::getId).collect(Collectors.toSet());
		List<DrRecordRelation> drRecordRelations = drRecordRelationService.list(Wrappers.<DrRecordRelation>lambdaQuery()
				.in(DrRecordRelation::getDoctorId, doctorIds));
		Set<Long> tuLuDoctorIds = drRecordRelations.stream().filter(i -> i.getAgencyId() == 2).map(DrRecordRelation::getDoctorId).collect(Collectors.toSet());
		if (CollectionUtil.isNotEmpty(tuLuDoctorIds)) {
			log.error("hainanDoctorInfoSyn 以下这些医生是桐庐医生，不需要同步，tuLuDoctorIds={}", tuLuDoctorIds);
			doctorIds.removeAll(tuLuDoctorIds);
			if (doctorIds.size() < 1) {
				log.error("hainanDoctorInfoSyn 排除桐庐医生后没有需要处理的医生，直接结束");
				return;
			}
			doctors = doctors.stream().filter(i -> !tuLuDoctorIds.contains(i.getId())).collect(Collectors.toList());
			doctorIds = doctors.stream().map(Doctor::getId).collect(Collectors.toSet());
			drRecordRelations = drRecordRelations.stream().filter(i -> !tuLuDoctorIds.contains(i.getDoctorId())).collect(Collectors.toList());
		}

		List<DrLicence> drLicences = drLicenceService.list(Wrappers.<DrLicence>lambdaQuery().in(DrLicence::getDoctorId, doctorIds));

		List<String> userCodes = doctorIds.stream().map(i -> "DR_" + i).collect(Collectors.toList());
		List<RecordWorkInfo> recordWorkInfos = recordWorkInfoService.list(Wrappers.<RecordWorkInfo>lambdaQuery()
				.in(RecordWorkInfo::getUserCode, userCodes));
		List<RecordUserInfo> recordUserInfos = recordUserInfoService.list(Wrappers.<RecordUserInfo>lambdaQuery()
				.in(RecordUserInfo::getUserCode, userCodes));

		Set<Integer> hospitalIds = doctors.stream().map(Doctor::getHospitalId).collect(Collectors.toSet());
		List<DrHospital> drHospitals = drHospitalService.list(Wrappers.<DrHospital>lambdaQuery().in(DrHospital::getId, hospitalIds));

		// 同步海南copy库
		synCopyData(doctors, drRecordRelations, drLicences, recordWorkInfos, recordUserInfos, drHospitals);

		// 同步海南ehp库
		synHainanEhpData(doctors, drRecordRelations, drLicences, recordWorkInfos, recordUserInfos, drHospitals);

		log.info("hainanDoctorInfoSyn 同步完成, doctorIds={}, 耗时={}ms", doctorIds, (System.currentTimeMillis() - begin));
	}

	private void synHainanEhpData(List<Doctor> doctors, List<DrRecordRelation> drRecordRelations, List<DrLicence> drLicences, List<RecordWorkInfo> recordWorkInfos, List<RecordUserInfo> recordUserInfos, List<DrHospital> drHospitals) {
		try {
			// 同步海南ehp库
			DynamicDataSourceContextHolder.push(DsName.HAI_NAN_EHP);
			Set<Long> doctorIdSet = doctors.stream().map(Doctor::getId).collect(Collectors.toSet());
			List<HaiNanDoctor> haiNanDoctors = BeanMapper.mapList(doctors, Doctor.class, HaiNanDoctor.class);
			haiNanDoctorService.saveOrUpdateBatch(haiNanDoctors);
			log.info("hainanDoctorInfoSyn 同步海南ehp库 doctor 表成功 doctorId={}", doctorIdSet);
			if (CollectionUtil.isNotEmpty(drRecordRelations)) {
				List<HaiNanDrRecordRelation> haiNanDrRecordRelations = BeanMapper.mapList(drRecordRelations, DrRecordRelation.class, HaiNanDrRecordRelation.class);
				haiNanDrRecordRelationService.saveOrUpdateBatch(haiNanDrRecordRelations);
				log.info("hainanDoctorInfoSyn 同步海南ehp库 dr_record_relation 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(drLicences)) {
				List<HainanDrLicence> hainanDrLicences = BeanMapper.mapList(drLicences, DrLicence.class, HainanDrLicence.class);
				hainanDrLicenceService.saveOrUpdateBatch(hainanDrLicences);
				log.info("hainanDoctorInfoSyn 同步海南ehp库 dr_licence 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(recordWorkInfos)) {
				List<HainanRecordWorkInfo> hainanRecordWorkInfos = BeanMapper.mapList(recordWorkInfos, RecordWorkInfo.class, HainanRecordWorkInfo.class);
				hainanRecordWorkInfoService.saveOrUpdateBatch(hainanRecordWorkInfos);
				log.info("hainanDoctorInfoSyn 同步海南ehp库 record_work_info 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(recordUserInfos)) {
				List<HainanRecordUserInfo> hainanRecordUserInfos = BeanMapper.mapList(recordUserInfos, RecordUserInfo.class, HainanRecordUserInfo.class);
				hainanRecordUserInfoService.saveOrUpdateBatch(hainanRecordUserInfos);
				log.info("hainanDoctorInfoSyn 同步海南ehp库 record_user_info 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(drHospitals)) {
				List<HainanDrHospital> hainanDrHospitals = BeanMapper.mapList(drHospitals, DrHospital.class, HainanDrHospital.class);
				hainanDrHospitals.forEach(i -> {
					i.setChangedAt(i.getChangedAt() == null ? new Date() : i.getChangedAt());
					i.setCreatedAt(i.getCreatedAt() == null ? new Date() : i.getCreatedAt());
				});
				log.info("hainanDoctorInfoSyn 同步海南ehp库 dr_hospital 表开始 doctorId={}, drHospitals={}", doctorIdSet, hainanDrHospitals);
				hainanDrHospitalService.saveOrUpdateBatch(hainanDrHospitals);
				log.info("hainanDoctorInfoSyn 同步海南ehp库 dr_hospital 表成功 doctorId={}", doctorIdSet);
			}

		} finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

	private void synCopyData(List<Doctor> doctors, List<DrRecordRelation> drRecordRelations, List<DrLicence> drLicences, List<RecordWorkInfo> recordWorkInfos, List<RecordUserInfo> recordUserInfos, List<DrHospital> drHospitals) {
		try {
			// 同步海南copy库
			DynamicDataSourceContextHolder.push(DsName.HAI_NAN_EHP_COPY);
			Set<Long> doctorIdSet = doctors.stream().map(Doctor::getId).collect(Collectors.toSet());
			List<HaiNanCopyDoctor> haiNanCopyDoctors = BeanMapper.mapList(doctors, Doctor.class, HaiNanCopyDoctor.class);
			haiNanCopyDoctorService.saveOrUpdateBatch(haiNanCopyDoctors);
			log.info("hainanDoctorInfoSyn 同步海南copy库 doctor 表成功 doctorId={}", doctorIdSet);

			if (CollectionUtil.isNotEmpty(drRecordRelations)) {
				List<HaiNanCopyDrRecordRelation> haiNanCopyDrRecordRelations = BeanMapper.mapList(drRecordRelations, DrRecordRelation.class, HaiNanCopyDrRecordRelation.class);
				haiNanCopyDrRecordRelationService.saveOrUpdateBatch(haiNanCopyDrRecordRelations);
				log.info("hainanDoctorInfoSyn 同步海南copy库 dr_record_relation 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(drHospitals)) {
				List<HainanCopyDrHospital> hainanCopyDrHospitals = BeanMapper.mapList(drHospitals, DrHospital.class, HainanCopyDrHospital.class);
				hainanCopyDrHospitalService.saveOrUpdateBatch(hainanCopyDrHospitals);
				log.info("hainanDoctorInfoSyn 同步海南copy库 dr_hospital 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(drLicences)) {
				List<HainanCopyDrLicence> hainanCopyDrLicences = BeanMapper.mapList(drLicences, DrLicence.class, HainanCopyDrLicence.class);
				hainanCopyDrLicenceService.saveOrUpdateBatch(hainanCopyDrLicences);
				log.info("hainanDoctorInfoSyn 同步海南copy库 dr_licence 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(recordWorkInfos)) {
				List<HainanCopyRecordWorkInfo> hainanCopyRecordWorkInfos = BeanMapper.mapList(recordWorkInfos, RecordWorkInfo.class, HainanCopyRecordWorkInfo.class);
				hainanCopyRecordWorkInfoService.saveOrUpdateBatch(hainanCopyRecordWorkInfos);
				log.info("hainanDoctorInfoSyn 同步海南copy库 record_work_info 表成功 doctorId={}", doctorIdSet);
			}

			if (CollectionUtil.isNotEmpty(recordUserInfos)) {
				List<HainanCopyRecordUserInfo> hainanCopyRecordUserInfos = BeanMapper.mapList(recordUserInfos, RecordUserInfo.class, HainanCopyRecordUserInfo.class);
				hainanCopyRecordUserInfoService.saveOrUpdateBatch(hainanCopyRecordUserInfos);
				log.info("hainanDoctorInfoSyn 同步海南copy库 record_user_info 表成功 doctorId={}", doctorIdSet);
			}
		} finally {
			DynamicDataSourceContextHolder.clear();
		}
	}
}
