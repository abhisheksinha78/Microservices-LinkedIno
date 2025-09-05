package org.example.share_persistence.Enum;



public enum Degree {
    Bachelors,
    Masters,
    Phd,
    Diploma;

    public static Degree fromString(String value) {
        for (Degree d : Degree.values()) {
            if (d.name().equalsIgnoreCase(value)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Invalid Degree: " + value);
    }

    }
