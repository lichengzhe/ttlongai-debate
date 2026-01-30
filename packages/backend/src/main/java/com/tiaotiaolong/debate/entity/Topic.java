package com.tiaotiaolong.debate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("topic")
public class Topic {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String difficulty;
    private String category;
    private Boolean isHot;
    private Boolean isDailyChallenge;
    private Integer participantCount;
    private Integer opinionCount;
    private LocalDateTime createdAt;
}
