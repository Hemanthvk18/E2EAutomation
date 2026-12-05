package api.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginRequest {

    public String userEmail;
    public String userPassword;

}


// Your classes use public fields and do not show the usual getters and setters,
// but they are still simple Java data objects used for JSON mapping—often informally called POJOs or DTOs.
// @JsonInclude and @JsonIgnoreProperties guide JSON serialization/deserialization.