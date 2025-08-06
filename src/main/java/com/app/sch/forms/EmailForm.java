package com.app.sch.forms;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmailForm {
    private String to;
    private String subject;
    private String body;

    // Getters and setters
}
