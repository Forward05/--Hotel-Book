package com.demo.modules.hotelservice.domain.dto;

import lombok.Data;

@Data
public class PoliciesDTO {
    /**
     * 政策类型
     */
    private String  policyType;
    /**
     * 政策内容
     */
    private String policyContent;

    /**
     * 政策名称
     */
    private String policyName;
}
