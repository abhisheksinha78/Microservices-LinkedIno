package org.example.share_persistence.ResponseBean;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperienceResponseBean {
    private UUID id;
    private String title;
    private String companyName;
    private String location;
    private String years;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentlyWorking;
    private String description;

}
