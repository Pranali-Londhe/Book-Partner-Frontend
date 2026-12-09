// Defines the frontend DTO package
package com.cg.frontend.dto;

// Imports the annotation to ignore extra JSON properties
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Imports the publication date datatype
import java.time.LocalDateTime;

// Ignores additional HAL response properties
@JsonIgnoreProperties(ignoreUnknown = true)

// Stores the associated book details
public record AssociatedBooksDto(

        // Stores the author ID
        String auId,

        // Stores the book ID
        String titleId,

        // Stores the book name
        String title,

        // Stores the book category
        String type,

        // Stores the book price
        Double price,

        // Stores the publication date
        LocalDateTime pubdate,

        // Stores the author order
        Byte auOrd,

        // Stores the royalty percentage
        Integer royaltyPer

) {} // End of AssociatedBooksDto