package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @NotNull(message = "user name is required")
    private String username;
    @NotNull(message = "Password is required")
    private String password;
}
