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

) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoySchedDto {
        private Integer roySchedId;
        private String titleId;
        private Integer lorange;
        private Integer hirange;
        private Integer royalty;

        public RoySchedDto() {}

        public Integer getRoySchedId() { return roySchedId; }
        public void setRoySchedId(Integer roySchedId) { this.roySchedId = roySchedId; }
        public String getTitleId() { return titleId; }
        public void setTitleId(String titleId) { this.titleId = titleId; }
        public Integer getLorange() { return lorange; }
        public void setLorange(Integer lorange) { this.lorange = lorange; }
        public Integer getHirange() { return hirange; }
        public void setHirange(Integer hirange) { this.hirange = hirange; }
        public Integer getRoyalty() { return royalty; }
        public void setRoyalty(Integer royalty) { this.royalty = royalty; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PublisherDtoForEmployee {

        private String pubId;
        private String pubName;
        private String city;
        private String state;
        private String country;

        public PublisherDtoForEmployee() {}

        public String getPubId()   { return pubId; }
        public void   setPubId(String pubId) { this.pubId = pubId; }

        public String getPubName()   { return pubName; }
        public void   setPubName(String pubName) { this.pubName = pubName; }

        public String getCity()   { return city; }
        public void   setCity(String city) { this.city = city; }

        public String getState()   { return state; }
        public void   setState(String state) { this.state = state; }

        public String getCountry()   { return country; }
        public void   setCountry(String country) { this.country = country; }

        /** e.g. "Boston, MA, USA" — only non-null parts joined */
        public String getFormattedLocation() {
            StringBuilder sb = new StringBuilder();
            if (city    != null && !city.isBlank())    sb.append(city);
            if (state   != null && !state.isBlank())   { if (sb.length() > 0) sb.append(", "); sb.append(state); }
            if (country != null && !country.isBlank()) { if (sb.length() > 0) sb.append(", "); sb.append(country); }
            return sb.length() > 0 ? sb.toString() : "—";
        }
    }

    public static class PageMetaDto {

        private int size;
        private long totalElements;
        private int totalPages;
        private int number;

        public PageMetaDto() {
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }
    }
} // End of AuthorDto