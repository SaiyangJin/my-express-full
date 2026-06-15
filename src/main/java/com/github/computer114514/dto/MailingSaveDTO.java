package com.github.computer114514.dto;

import lombok.Data;

@Data
public class MailingSaveDTO {
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String itemInfo;
}
