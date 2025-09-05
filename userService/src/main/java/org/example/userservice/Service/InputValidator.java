
package org.example.userservice.Service;

import org.example.share_persistence.Enum.Degree;

import java.util.List;

public class InputValidator {

    private static final String TEXT_REGEX = "^[a-zA-Z ]+$";
    private static final String TEXT_WITH_COMMA_REGEX = "^[a-zA-Z ,]+$";
    private static final String ALPHANUMERIC_REGEX = "^[a-zA-Z0-9 ]+$";
    private static final String EXPERIENCE_REGEX = "^[0-9]{1,2} ?(year|years|yr|yrs)?$";
    private static final String JOB_TYPE_REGEX = "^[a-zA-Z\\- ]+$"; // e.g., Full-time, Part-time
    private static final String WORK_MODE_REGEX = "^(remote|onsite|hybrid)$"; // case-insensitive
    private static final String EXPERIENCE_YEARS_REGEX = "^[0-9]{1,2}$"; // e.g., 1,5,10



    // ===== Job and user filters =====
    public static void validateJobTitle(String title) {
        if (title != null && !title.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("Job title should only contain alphabets and spaces.");
        }
    }

    public static void validateJobSkill(String skill) {
        if (skill != null && !skill.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("Skill should only contain alphabets and spaces.");
        }
    }

    public static void validateJobExperience(String experience) {
        if (experience != null && !experience.matches(EXPERIENCE_REGEX)) {
            System.out.println("experiemce"+experience);
            throw new IllegalArgumentException("Experience should be a valid number with optional 'years'.");
        }
    }

    public static void validateJobLocation(String location) {
        if (location != null && !location.matches(TEXT_WITH_COMMA_REGEX)) {
            throw new IllegalArgumentException("Job location should only contain alphabets, spaces, and commas.");
        }
    }

    public static void validateCompanyName(String company) {
        if (company != null && !company.matches(ALPHANUMERIC_REGEX)) {
            throw new IllegalArgumentException("Company name should be alphanumeric.");
        }
    }

    public static void validateJobType(String jobType) {
        if (jobType != null && !jobType.matches(JOB_TYPE_REGEX)) {
            throw new IllegalArgumentException("Job type is invalid (e.g., Full-time, Part-time, Internship).");
        }
    }


    public static void validateSalary(Double salary) {
        if (salary != null && salary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative.");
        }
    }

    public static void validateIndustry(String industry) {
        if (industry != null && !industry.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("Industry should contain only alphabets and spaces.");
        }
    }

    public static void validateWorkMode(String workMode) {
        if (workMode != null && !workMode.toLowerCase().matches(WORK_MODE_REGEX)) {
            throw new IllegalArgumentException("Work mode must be one of: Remote, Onsite, Hybrid.");
        }
    }

    public static void validatePostedBy(String postedBy) {
        if (postedBy != null && !postedBy.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("PostedBy should only contain alphabets and spaces.");
        }
    }

    // ===== User filters =====
    public static void validateName(String name) {
        if (name != null && !name.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("Name should only contain alphabets and spaces.");
        }
    }

    public static void validateLocation(String location) {
        if (location != null && !location.matches(TEXT_WITH_COMMA_REGEX)) {
            throw new IllegalArgumentException("Location should only contain alphabets, spaces, and commas.");
        }
    }

    public static void validateProfileHeadline(String profileHeadline) {
        if (profileHeadline != null && !profileHeadline.matches(ALPHANUMERIC_REGEX)) {
            throw new IllegalArgumentException("Profile headline should be alphanumeric only.");
        }
    }

    public static void validatePostKeyword(String postKeyword) {
        if (postKeyword != null && !postKeyword.matches(ALPHANUMERIC_REGEX)) {
            throw new IllegalArgumentException("Post keyword should be alphanumeric only.");
        }
    }

    public static void validateDegree(List<Degree> degrees) {
        if (degrees != null) {
            for (Degree degree : degrees) {
                if (degree == null) {
                    throw new IllegalArgumentException("Degree list contains null value.");
                }
            }
        }
    }

    public static void validateSkillNames(List<String> skills) {
        if (skills != null) {
            for (String skill : skills) {
                if (skill != null && !skill.matches(TEXT_REGEX)) {
                    throw new IllegalArgumentException("Skill name should contain only alphabets and spaces.");
                }
            }
        }
    }

    public static void validateGroupNames(List<String> groups) {
        if (groups != null) {
            for (String group : groups) {
                if (group != null && !group.matches(TEXT_REGEX)) {
                    throw new IllegalArgumentException("Group name should contain only alphabets and spaces.");
                }
            }
        }
    }

    public static void validateExperienceTitle(String title) {
        if (title != null && !title.matches(TEXT_REGEX)) {
            throw new IllegalArgumentException("Experience title should contain only alphabets and spaces.");
        }
    }

    public static void validateExperienceCompany(String company) {
        if (company != null && !company.matches(ALPHANUMERIC_REGEX)) {
            throw new IllegalArgumentException("Experience company should be alphanumeric only.");
        }
    }

    public static void validateExperienceYears(String years) {
        if (years != null && !years.matches(EXPERIENCE_YEARS_REGEX)) {
            throw new IllegalArgumentException("Experience years should be a valid number (e.g., 1, 5, 10).");
        }
    }
}
