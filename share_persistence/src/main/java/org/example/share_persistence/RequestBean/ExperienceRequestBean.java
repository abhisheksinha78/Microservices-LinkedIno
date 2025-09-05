package org.example.share_persistence.RequestBean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperienceRequestBean {
    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 100, message = "Company name must be between 2 and 100 characters")
    private String companyName;

    @NotBlank(message = "Location is required")
    @Size(min = 2, max = 100, message = "Location must be between 2 and 100 characters")
    private String location;

    @NotBlank(message = "Years of experience is required")
    @Pattern(regexp = "^[0-9]{1,2} ?(year|years|yr|yrs)?$", message = "Years must be a valid number (e.g., 2 years, 5yrs)")
    private String years;

    @PastOrPresent(message = "Start date must be in the past or today")
    private LocalDate startDate;

    private LocalDate endDate; // optional if currentlyWorking = true

    private boolean currentlyWorking;

    @Size(max = 500, message = "Description can be up to 500 characters")
    private String description;

}
