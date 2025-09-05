package org.example.share_persistence.RequestBean;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.share_persistence.Enum.Degree;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EducationRequestBean {
    private UUID id;
    @NotBlank(message = "School name is required")
    @Size(min = 2, max = 150, message = "School name must be between 2 and 150 characters")
    private String school;

    @NotNull(message = "Degree is required")
    private Degree degree;

    @NotBlank(message = "Field of study is required")
    @Size(min = 2, max = 100, message = "Field of study must be between 2 and 100 characters")
    private String fieldOfStudy;

    @NotNull(message = "Start date is required")
    @PastOrPresent(message = "Start date must be in the past or today")
    private LocalDate startDate;

    private LocalDate endDate;

    @Size(max = 500, message = "Description can be up to 500 characters")
    private String description;
}
