package com.tiaotiaolong.debate.controller;

import com.tiaotiaolong.debate.entity.Topic;
import com.tiaotiaolong.debate.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    @Autowired
    private TopicService topicService;

    @GetMapping
    public List<Topic> getTopics(@RequestParam(required = false) String category) {
        return topicService.getTopics(category);
    }

    @GetMapping("/{id}")
    public Topic getTopic(@PathVariable Long id) {
        return topicService.getById(id);
    }

    @GetMapping("/daily")
    public Topic getDailyChallenge() {
        return topicService.getDailyChallenge();
    }
}
