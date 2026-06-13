package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.Comment;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 评价表持久化层
 * @Description 概述

 * @version 2015年6月21日 下午3:40:00 by chenlin
 */
public interface ICommentDao extends IEntityDao<Comment, Long> {

    List<Comment> findCommentListByDoctorId(Long doctorId, Integer result);

}
