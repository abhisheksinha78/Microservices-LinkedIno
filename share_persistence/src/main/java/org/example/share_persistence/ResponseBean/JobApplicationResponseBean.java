package org.example.share_persistence.ResponseBean;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.Enum.JobApplicationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobApplicationResponseBean {
    private UUID id;
    private LocalDateTime appliedAt;
    private JobApplicationStatus status;
    private String userName;
    private UUID jobId;
//    private byte[] resume;
    private String resumeFileName;
}

