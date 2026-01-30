package com.tiaotiaolong.debate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("opinion")
public class Opinion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long topicId;
    private Long userId;
    private String stance;
    private String content;
    private Integer likeCount;
    private Integer replyCount;
    private LocalDateTime createdAt;
}
