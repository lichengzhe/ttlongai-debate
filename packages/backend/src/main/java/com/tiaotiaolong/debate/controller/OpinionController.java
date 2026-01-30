package com.tiaotiaolong.debate.controller;

import com.tiaotiaolong.debate.entity.Opinion;
import com.tiaotiaolong.debate.service.OpinionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OpinionController {
    @Autowired
    private OpinionService opinionService;

    @GetMapping("/topics/{topicId}/opinions")
    public List<Opinion> getOpinions(
            @PathVariable Long topicId,
            @RequestParam(required = false) String stance) {
        return opinionService.getByTopicId(topicId, stance);
    }

    @GetMapping("/opinions/{id}")
    public Opinion getOpinion(@PathVariable Long id) {
        return opinionService.getById(id);
    }

    @PostMapping("/topics/{topicId}/opinions")
    public void createOpinion(
            @PathVariable Long topicId,
            @RequestBody Map<String, String> body) {
        Opinion opinion = new Opinion();
        opinion.setTopicId(topicId);
        opinion.setUserId(1L); // Mock user
        opinion.setStance(body.get("stance"));
        opinion.setContent(body.get("content"));
        opinion.setLikeCount(0);
        opinion.setReplyCount(0);
        opinionService.create(opinion);
    }

    @PostMapping("/opinions/{id}/like")
    public void likeOpinion(@PathVariable Long id) {
        opinionService.like(id);
    }
}
