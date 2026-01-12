package com.hackerrank.sample.model;

import java.io.Serializable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a simplified domain model used for the challenge.
 * This entity will be incrementally evolved to represent product detail data.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Model implements Serializable {

    @Id
    @NotNull
    private Long id;

    @NotBlank
    private String name;

    private String description;
}
