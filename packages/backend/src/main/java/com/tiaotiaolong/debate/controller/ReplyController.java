package com.tiaotiaolong.debate.controller;

import com.tiaotiaolong.debate.entity.Reply;
import com.tiaotiaolong.debate.service.ReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/opinions")
public class ReplyController {
    @Autowired
    private ReplyService replyService;

    @GetMapping("/{opinionId}/replies")
    public List<Reply> getReplies(@PathVariable Long opinionId) {
        return replyService.getByOpinionId(opinionId);
    }

    @PostMapping("/{opinionId}/replies")
    public void createReply(
            @PathVariable Long opinionId,
            @RequestBody Map<String, String> body) {
        Reply reply = new Reply();
        reply.setOpinionId(opinionId);
        reply.setUserId(1L);
        reply.setContent(body.get("content"));
        reply.setLikeCount(0);
        replyService.create(reply);
    }
}
