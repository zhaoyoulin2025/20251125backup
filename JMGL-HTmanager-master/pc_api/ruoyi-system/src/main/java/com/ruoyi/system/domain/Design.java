package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 设计管理对象 design
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@Data
public class Design extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */

    private Long id;



    /** 店铺ID（原外键，引用sop表id） */

    private Long shopId;

    /** 客户ID（原外键） */

    private Long clientId;

    @Excel(name = "店铺名称")
    private String shopName;

    @Excel(name = "当前阶段")
    private String statusName;

    @Excel(name = "客户名称")
    private String nickName;

    private String nowType;
    @Excel(name = "进行时间")
    private int startTimeToTodayDays;
    @Excel(name = "当前节点时间")
    private int upTimeToTodayDays;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startTime;

    private Date datetime;

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date upTime;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setShopId(Long shopId) 
    {
        this.shopId = shopId;
    }

    public Long getShopId() 
    {
        return shopId;
    }

    public void setClientId(Long clientId) 
    {
        this.clientId = clientId;
    }

    public Long getClientId() 
    {
        return clientId;
    }

    public void setUpTime(Date upTime)
    {
        this.upTime = upTime;
    }

    public Date getUpTime()
    {
        return upTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("shopId", getShopId())
            .append("clientId", getClientId())
            .append("upTime", getUpTime())
            .toString();
    }
}
