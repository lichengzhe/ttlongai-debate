package com.tiaotiaolong.debate.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tiaotiaolong.debate.entity.Topic;
import com.tiaotiaolong.debate.mapper.TopicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TopicService {
    @Autowired
    private TopicMapper topicMapper;

    public List<Topic> getTopics(String category) {
        QueryWrapper<Topic> wrapper = new QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq("category", category);
        }
        wrapper.orderByDesc("created_at");
        return topicMapper.selectList(wrapper);
    }

    public Topic getById(Long id) {
        return topicMapper.selectById(id);
    }

    public Topic getDailyChallenge() {
        QueryWrapper<Topic> wrapper = new QueryWrapper<>();
        wrapper.eq("is_daily_challenge", true);
        return topicMapper.selectOne(wrapper);
    }
}
