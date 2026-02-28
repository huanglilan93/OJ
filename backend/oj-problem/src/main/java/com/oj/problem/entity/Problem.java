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
 * æ ¸å¿ƒé¢˜åº“è¡¨
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("biz_problem")
@ApiModel(value = "Problem对象", description = "æ ¸å¿ƒé¢˜åº“è¡¨")
public class Problem implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("é¢˜ç›®ç‰©ç†ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("ç§Ÿæˆ·IDï¼ˆ0ä»£è¡¨ç³»ç»Ÿå…¬å…±é¢˜åº“ï¼Œå…¶ä»–ä¸ºç§æœ‰ï¼‰")
    @TableField("tenant_id")
    private Long tenantId;

    @ApiModelProperty("å¤–éƒ¨å±•ç¤ºç¼–å·ï¼ˆå¦‚ï¼šP1001ï¼‰")
    @TableField("display_id")
    private String displayId;

    @ApiModelProperty("é¢˜ç›®ä¸»æ ‡é¢˜")
    @TableField("title")
    private String title;

    @ApiModelProperty("é¢˜ç›®èƒŒæ™¯ä¸Žæè¿°")
    @TableField("description")
    private String description;

    @ApiModelProperty("è¾“å…¥è¾“å‡ºæ ¼å¼è§„èŒƒæè¿°")
    @TableField("io_format")
    private String ioFormat;

    @ApiModelProperty("å®˜æ–¹é¢˜è§£è®²ä¹‰")
    @TableField("editorial_md")
    private String editorialMd;

    @ApiModelProperty("æ ‡å‡†æ¼”ç¤ºç¨‹åºä»£ç (STD)")
    @TableField("std_code")
    private String stdCode;

    @ApiModelProperty("é¢˜ç›®ç•Œé¢çš„æ ·ä¾‹æ•°æ®åŠè§£é‡Š")
    @TableField("sample_cases")
    private String sampleCases;

    @ApiModelProperty("éš¾åº¦è¯„å®š 0~7")
    @TableField("difficulty")
    private Integer difficulty;

    @ApiModelProperty("å…¨å±€æ—¶é—´é™åˆ¶ï¼ˆæ¯«ç§’ï¼‰")
    @TableField("time_limit_ms")
    private Integer timeLimitMs;

    @ApiModelProperty("å…¨å±€ç©ºé—´é™åˆ¶ï¼ˆKBï¼‰")
    @TableField("memory_limit_kb")
    private Integer memoryLimitKb;

    @ApiModelProperty("æ˜¯å¦åœ¨é¢˜åº“ä¸­å…¬å¼€")
    @TableField("is_public")
    private Byte isPublic;

    @ApiModelProperty("åˆ›å»ºæ—¶é—´")
    @TableField("create_time")
    private LocalDateTime createTime;
}
