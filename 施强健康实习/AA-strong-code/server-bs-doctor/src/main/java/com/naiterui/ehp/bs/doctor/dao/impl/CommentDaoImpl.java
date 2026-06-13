package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Comment;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ICommentDao;

@Repository
public class CommentDaoImpl extends DefaultBaseDaoImpl<Comment, Long> implements ICommentDao {

    @Override
    public List<Comment> findCommentListByDoctorId(Long doctorId, Integer result) {
        return super.find("from Comment where doctorId = ?  and result = ? order by createAt desc ", doctorId, result);
    }

}
