package org.example.share_persistence.RequestBean;


import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Enum.JobApplicationStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import static org.example.share_persistence.Enum.JobApplicationStatus.PENDING;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobApplicationRequestBean {
    private UUID id;

    @Enumerated(EnumType.STRING)
    private JobApplicationStatus status = PENDING;

    @NotNull(message = "User is required")
    private User user;

    @NotNull(message = "Job ID is required")
    private UUID jobId;
    private MultipartFile resume;
}
