// WebhookRequest.java
package com.bajaj.assessment;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WebhookRequest {

    private String name;

    @JsonProperty("regNo ")
    private String regNo;

    @JsonProperty("email ")
    private String email;

    public WebhookRequest() {}

    public WebhookRequest(String name, String regNo, String email) {
        this.name = name;
        this.regNo = regNo;
        this.email = email;
    }

}
