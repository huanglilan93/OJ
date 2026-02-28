package com.oj.problem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * AIå­¦æƒ…åˆ†æžä¸Žè¯Šæ–­æŠ¥å‘Š
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("biz_ai_report")
@ApiModel(value = "AiReport对象", description = "AIå­¦æƒ…åˆ†æžä¸Žè¯Šæ–­æŠ¥å‘Š")
public class AiReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("æŠ¥å‘Šåˆ†æžå•ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("è¢«è¯Šæ–­çš„å­¦ç”ŸID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("è§¦å‘æ­¤æ¬¡åˆ†æžçš„æ•™ç»ƒID")
    @TableField("coach_id")
    private Long coachId;

    @ApiModelProperty("å–æ ·åˆ†æžçš„èµ·å§‹æ—¶é—´æ®µ")
    @TableField("time_range_start")
    private LocalDateTime timeRangeStart;

    @ApiModelProperty("å–æ ·åˆ†æžçš„æˆªæ­¢æ—¶é—´æ®µ")
    @TableField("time_range_end")
    private LocalDateTime timeRangeEnd;

    @ApiModelProperty("å‘æ¨¡åž‹å‘é€çš„æ ¸å¿ƒä¸Šä¸‹æ–‡ç»„åˆ")
    @TableField("raw_prompt")
    private String rawPrompt;

    @ApiModelProperty("AI åå‡ºçš„æ˜“é”™ç‚¹å½’å› è§£æž")
    @TableField("llm_summary")
    private String llmSummary;

    @ApiModelProperty("AI é‰´å®šå‡ºçš„æ ‡ç­¾é›†åˆé›†åˆ(å¯¹åº”biz_tag.id)")
    @TableField("pitfall_tags_json")
    private String pitfallTagsJson;

    @ApiModelProperty("çŠ¶æ€ï¼ˆ0: ç”Ÿæˆä¸­, 1: æˆåŠŸ, 2: APIè¶…æ—¶å¤±è´¥ï¼‰")
    @TableField("status")
    private Byte status;

    @ApiModelProperty("æŠ¥å‘Šç”Ÿæˆæ—¶é—´")
    @TableField("create_time")
    private LocalDateTime createTime;
}
