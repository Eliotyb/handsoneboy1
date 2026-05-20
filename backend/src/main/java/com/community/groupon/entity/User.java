package com.community.groupon.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String name;
    @TableField(exist = false)
    private String nickname;
    private String phone;
    @TableField(exist = false)
    private String email;
    @TableField(exist = false)
    private String avatar;
    private String address;
    private Integer role;
    private Date createTime;
    private Date updateTime;
}