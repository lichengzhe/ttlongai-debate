package com.tiaotiaolong.debate.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tiaotiaolong.debate.entity.Reply;
import com.tiaotiaolong.debate.mapper.ReplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReplyService {
    @Autowired
    private ReplyMapper replyMapper;

    public List<Reply> getByOpinionId(Long opinionId) {
        QueryWrapper<Reply> wrapper = new QueryWrapper<>();
        wrapper.eq("opinion_id", opinionId);
        wrapper.orderByDesc("created_at");
        return replyMapper.selectList(wrapper);
    }

    public void create(Reply reply) {
        replyMapper.insert(reply);
    }
}
