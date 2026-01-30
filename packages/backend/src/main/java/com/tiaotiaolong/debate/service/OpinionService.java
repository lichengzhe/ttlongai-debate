package com.tiaotiaolong.debate.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tiaotiaolong.debate.entity.Opinion;
import com.tiaotiaolong.debate.mapper.OpinionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OpinionService {
    @Autowired
    private OpinionMapper opinionMapper;

    public List<Opinion> getByTopicId(Long topicId, String stance) {
        QueryWrapper<Opinion> wrapper = new QueryWrapper<>();
        wrapper.eq("topic_id", topicId);
        if (stance != null && !stance.isEmpty()) {
            wrapper.eq("stance", stance);
        }
        wrapper.orderByDesc("created_at");
        return opinionMapper.selectList(wrapper);
    }

    public Opinion getById(Long id) {
        return opinionMapper.selectById(id);
    }

    public void create(Opinion opinion) {
        opinionMapper.insert(opinion);
    }

    public void like(Long id) {
        Opinion opinion = opinionMapper.selectById(id);
        if (opinion != null) {
            opinion.setLikeCount(opinion.getLikeCount() + 1);
            opinionMapper.updateById(opinion);
        }
    }
}
