// Defines the frontend DTO package
package com.cg.frontend.dto;

// Imports the annotation to ignore additional HAL properties
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Ignores properties such as _links during deserialization
@JsonIgnoreProperties(ignoreUnknown = true)

// Defines the data transferred from the backend
public record AuthorDto(

        // Stores the author ID
        String auId,

        // Stores the author's last name
        String auLname,

        // Stores the author's first name
        String auFname,

        // Stores the phone number
        String phone,

        // Stores the address
        String address,

        // Stores the city
        String city,

        // Stores the state
        String state,

        // Stores the ZIP code
        String zip,

        // Stores the contract status
        Integer contract

) {} // End of AuthorDto