package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 评论举报实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_comment_report")
public class CommentReport extends BaseEntity {
    
    /**
     * 举报者ID
     */
    private Long userId;
    
    /**
     * 被举报的评论ID
     */
    private Long commentId;
    
    /**
     * 举报原因
     */
    private String reason;
    
    /**
     * 举报原因类型
     * 1-广告骚扰 2-色情低俗 3-暴力敏感 4-违法违规 5-其他
     */
    private Integer reasonType;
    
    /**
     * 举报状态 0-待处理 1-已处理 2-已忽略
     */
    private Integer status;
    
    /**
     * 处理备注
     */
    private String remark;
    
    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}
