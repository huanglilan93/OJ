package com.oj.problem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * çŸ¥è¯†ç‚¹åŠæ˜“é”™ç‚¹æ ‡ç­¾
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("biz_tag")
@ApiModel(value = "Tag对象", description = "çŸ¥è¯†ç‚¹åŠæ˜“é”™ç‚¹æ ‡ç­¾")
public class Tag implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("æ ‡ç­¾ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("æ ‡ç­¾åç§°")
    @TableField("name")
    private String name;

    @ApiModelProperty("æ ‡ç­¾ç±»åž‹ï¼ˆ0:åŸºç¡€çŸ¥è¯†ç‚¹, 1:æ˜“é”™ç‚¹/è®¤çŸ¥éš¾ç‚¹, 2:é€‚ç”¨èµ›åˆ¶ï¼‰")
    @TableField("type")
    private Byte type;
}
