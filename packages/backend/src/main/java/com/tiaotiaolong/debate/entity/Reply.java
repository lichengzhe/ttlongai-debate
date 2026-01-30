package com.tiaotiaolong.debate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reply")
public class Reply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long opinionId;
    private Long userId;
    private String content;
    private Integer likeCount;
    private LocalDateTime createdAt;
}
