// Defines the frontend controller package
package com.cg.frontend.controller;

// Imports the Author DTO
import com.cg.frontend.dto.AuthorDto;

// Imports the AuthorService
import com.cg.frontend.service.AuthorService;


// Imports HTTP response handling
import org.springframework.http.ResponseEntity;

// Imports the MVC controller annotation
import org.springframework.stereotype.Controller;

// Imports Model for Thymeleaf
import org.springframework.ui.Model;

// Imports request mapping annotations
import org.springframework.web.bind.annotation.*;

// Imports redirect attributes for success messages
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Imports backend HTTP exception handling
import org.springframework.web.client.RestClientResponseException;

// Imports backend connection exception handling
import org.springframework.web.client.RestClientException;

// Imports Java collections
import java.util.List;
import java.util.Comparator;
import java.util.Locale;

// Registers the frontend controller
@Controller

// Defines the common Authors URL
@RequestMapping("/authors")
public class AuthorController {

    // Stores the AuthorService dependency
    private final AuthorService authorService;

    // Defines records displayed per page
    private static final int PAGE_SIZE = 10;

    // Injects the AuthorService
    public AuthorController(AuthorService authorService) {

        // Initializes the service
        this.authorService = authorService;
    }


    // ==========================================
    // PAGE 1: VIEW ALL AUTHORS
    // ==========================================

    // Handles the Author Directory GET request
    @GetMapping
    public String showAuthors(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "") String state,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        // Loads directory records and filters
        loadDirectory(search, city, state, page, model);

        // Opens the Author Directory
        return "authors/list";
    }


    // Loads directory data for all four pages
    private void loadDirectory(
            String search,
            String city,
            String state,
            int page,
            Model model) {

        // Retrieves all author records
        List<AuthorDto> allAuthors =
                authorService.getAuthorList();

        // Creates the city dropdown values
        List<String> cities = allAuthors.stream()

                // Extracts cities
                .map(AuthorDto::city)

                // Removes empty values
                .filter(value -> value != null &&
                        !value.isBlank())

                // Removes duplicates
                .distinct()

                // Sorts alphabetically
                .sorted()

                // Converts into a list
                .toList();

        // Creates the state dropdown values
        List<String> states = allAuthors.stream()

                // Extracts states
                .map(AuthorDto::state)

                // Removes empty values
                .filter(value -> value != null &&
                        !value.isBlank())

                // Removes duplicates
                .distinct()

                // Sorts alphabetically
                .sorted()

                // Converts into a list
                .toList();

        // Normalizes the search keyword
        String keyword = normalize(search).trim();

        // Filters author records
        List<AuthorDto> filteredAuthors = allAuthors.stream()

                // Searches by ID or name
                .filter(author -> keyword.isEmpty() ||
                        normalize(author.auId()).contains(keyword) ||
                        (normalize(author.auFname()) + " " +
                        normalize(author.auLname())).contains(keyword))

                // Filters by city
                .filter(author -> city.isBlank() ||
                        city.equalsIgnoreCase(author.city()))

                // Filters by state
                .filter(author -> state.isBlank() ||
                        state.equalsIgnoreCase(author.state()))

                // Sorts records by author ID
                .sorted(Comparator.comparing(AuthorDto::auId))

                // Converts into a list
                .toList();

        // Counts matching records
        int filteredCount = filteredAuthors.size();

        // Calculates total pages
        int totalPages = Math.max(1,
                (int) Math.ceil(
                        (double) filteredCount / PAGE_SIZE));

        // Validates the current page
        int currentPage = Math.max(
                1, Math.min(page, totalPages));

        // Calculates the first record index
        int startIndex = (currentPage - 1) * PAGE_SIZE;

        // Calculates the final record index
        int endIndex = Math.min(
                startIndex + PAGE_SIZE, filteredCount);

        // Extracts records for the current page
        List<AuthorDto> pageAuthors =
                filteredAuthors.subList(startIndex, endIndex);

        // Sends the webpage title
        model.addAttribute("pageTitle", "Author Directory");

        // Sends author records
        model.addAttribute("authors", pageAuthors);

        // Sends city dropdown values
        model.addAttribute("cities", cities);

        // Sends state dropdown values
        model.addAttribute("states", states);

        // Preserves the search keyword
        model.addAttribute("search", search);

        // Preserves the selected city
        model.addAttribute("selectedCity", city);

        // Preserves the selected state
        model.addAttribute("selectedState", state);

        // Sends the total author count
        model.addAttribute("totalAuthors", allAuthors.size());

        // Sends the matching record count
        model.addAttribute("filteredCount", filteredCount);

        // Sends the current page
        model.addAttribute("currentPage", currentPage);

        // Sends the total pages
        model.addAttribute("totalPages", totalPages);

        // Sends the starting record number
        model.addAttribute("startRecord",
                filteredCount == 0 ? 0 : startIndex + 1);

        // Sends the ending record number
        model.addAttribute("endRecord", endIndex);
    }


    // Safely converts text into lowercase
    private String normalize(String value) {

        // Handles null values
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT);
    }


    // Returns the raw author JSON response
    @GetMapping("/data")
    @ResponseBody
    public ResponseEntity<String> getAllAuthors() {

        // Calls the backend GET API
        return authorService.getAllAuthors();
    }


    // ==========================================
    // PAGE 2: ADD AUTHOR
    // ==========================================

    // Opens the Add Author popup
    @GetMapping("/add")
    public String showAddAuthor(Model model) {

        // Creates an empty author form
        AuthorDto author = new AuthorDto(
                "", "", "", "", "",
                "", "", "", null);

        // Opens the common author form in Add mode
        return showAuthorForm(author, false, null, model);
    }


    // Receives the submitted Add Author form
    @PostMapping("/add")
    public String submitAddAuthor(
            @ModelAttribute AuthorDto author,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Removes unnecessary spaces
        author = cleanAuthor(author);

        // Validates the entered details
        String error = validateAuthor(author);

        // Checks whether validation failed
        if (error != null) {

            // Reopens the popup with the error
            return showAuthorForm(author, false, error, model);
        }

        try {

            // Calls the backend POST API
            authorService.addAuthor(author);

            // Creates the success message
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Author added successfully!");

            // Returns to the Author Directory
            return "redirect:/authors";

        } catch (RestClientException exception) {

            // Displays the backend error
            return showAuthorForm(
                    author, false,
                    getErrorMessage(exception), model);
        }
    }


    // Preserves the existing JSON POST endpoint
    @PostMapping
    @ResponseBody
    public ResponseEntity<String> addAuthor(
            @RequestBody AuthorDto author) {

        // Calls the backend POST API
        return authorService.addAuthor(author);
    }


    // ==========================================
    // PAGE 3: UPDATE AUTHOR
    // ==========================================

    // Opens the Update Author popup
    @GetMapping("/{auId}/edit")
    public String showUpdateAuthor(
            @PathVariable("auId") String auId,
            Model model) {

        // Retrieves existing author details
        AuthorDto author =
                authorService.getAuthorById(auId);

        // Opens the common form in Update mode
        return showAuthorForm(author, true, null, model);
    }


    // Receives the submitted Update Author form
    @PostMapping("/{auId}/edit")
    public String submitUpdateAuthor(
            @PathVariable("auId") String auId,
            @ModelAttribute AuthorDto author,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Preserves the original author ID
        author = new AuthorDto(
                auId,
                author.auLname(),
                author.auFname(),
                author.phone(),
                author.address(),
                author.city(),
                author.state(),
                author.zip(),
                author.contract());

        // Removes unnecessary spaces
        author = cleanAuthor(author);

        // Validates the updated details
        String error = validateAuthor(author);

        // Checks whether validation failed
        if (error != null) {

            // Reopens the popup with the error
            return showAuthorForm(author, true, error, model);
        }

        try {

            // Calls the backend PUT API
            authorService.updateAuthor(auId, author);

            // Creates the success message
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Author updated successfully!");

            // Returns to the Author Directory
            return "redirect:/authors";

        } catch (RestClientException exception) {

            // Displays the backend error
            return showAuthorForm(
                    author, true,
                    getErrorMessage(exception), model);
        }
    }


    // Preserves the existing JSON PUT endpoint
    @PutMapping("/{auId}")
    @ResponseBody
    public ResponseEntity<String> updateAuthor(
            @PathVariable("auId") String auId,
            @RequestBody AuthorDto author) {

        // Calls the backend PUT API
        return authorService.updateAuthor(auId, author);
    }


    // ==========================================
    // PAGE 4: VIEW ASSOCIATED BOOKS
    // ==========================================

    // Opens the Associated Books popup
    @GetMapping("/{auId}/books/view")
    public String showAssociatedBooks(
            @PathVariable("auId") String auId,
            Model model) {

        // Loads the directory behind the popup
        loadDirectory("", "", "", 1, model);

        // Retrieves the selected author
        AuthorDto author =
                authorService.getAuthorById(auId);

        // Sends the selected author details
        model.addAttribute("selectedAuthor", author);

        // Sends the associated book records
        model.addAttribute("books",
                authorService.getAssociatedBookList(auId));

        // Opens the associated books template
        return "authors/detail";
    }


    // Preserves the existing books JSON endpoint
    @GetMapping("/{auId}/books")
    @ResponseBody
    public ResponseEntity<String> getAssociatedBooks(
            @PathVariable("auId") String auId) {

        // Calls the backend GET API
        return authorService.getAssociatedBooks(auId);
    }


    // ==========================================
    // COMMON ADD AND UPDATE FORM
    // ==========================================

    // Prepares the shared popup template
    private String showAuthorForm(
            AuthorDto author,
            boolean editMode,
            String error,
            Model model) {

        // Loads the directory behind the popup
        loadDirectory("", "", "", 1, model);

        // Sends the form details
        model.addAttribute("authorForm", author);

        // Specifies Add or Update mode
        model.addAttribute("editMode", editMode);

        // Sets the popup heading
        model.addAttribute("formTitle",
                editMode ? "Update Author" : "Add New Author");

        // Sets the submit button text
        model.addAttribute("buttonText",
                editMode ? "Save Changes" : "Add Author");

        // Sends the validation error
        model.addAttribute("errorMessage", error);

        // Opens the shared popup template
        return "authors/form";
    }


    // ==========================================
    // FORM VALIDATION
    // ==========================================

    // Validates author details
    private String validateAuthor(AuthorDto author) {

        // Validates the author ID format
        if (author.auId() == null ||
                !author.auId().matches("[0-9]{3}-[0-9]{2}-[0-9]{4}")) {
            return "Author ID must follow the format 123-45-6789.";
        }

        // Validates the first name
        if (author.auFname() == null ||
                author.auFname().length() > 60) {
            return "Enter a valid first name (maximum 60 characters).";
        }

        // Validates the last name
        if (author.auLname() == null ||
                author.auLname().length() > 60) {
            return "Enter a valid last name (maximum 60 characters).";
        }

        // Validates the phone length
        if (author.phone() != null &&
                author.phone().length() > 25) {
            return "Phone number cannot exceed 25 characters.";
        }

        // Validates the address length
        if (author.address() != null &&
                author.address().length() > 100) {
            return "Address cannot exceed 100 characters.";
        }

        // Validates the city length
        if (author.city() != null &&
                author.city().length() > 50) {
            return "City cannot exceed 50 characters.";
        }

        // Validates the state length
        if (author.state() != null &&
                author.state().length() > 20) {
            return "State cannot exceed 20 characters.";
        }

        // Validates the ZIP code
        if (author.zip() != null &&
                !author.zip().matches("[0-9]{5}")) {
            return "ZIP code must contain exactly 5 digits.";
        }

        // Validates the contract value
        if (author.contract() == null) {
            return "Contract value is required.";
        }

        // Indicates successful validation
        return null;
    }


    // Removes unnecessary spaces from form values
    private AuthorDto cleanAuthor(AuthorDto author) {

        // Creates a cleaned author object
        return new AuthorDto(
                clean(author.auId()),
                clean(author.auLname()),
                clean(author.auFname()),
                clean(author.phone()),
                clean(author.address()),
                clean(author.city()),
                clean(author.state()),
                clean(author.zip()),
                author.contract());
    }


    // Converts empty strings into null values
    private String clean(String value) {

        // Removes spaces and handles empty fields
        return value == null || value.isBlank()
                ? null : value.trim();
    }


    // Converts backend errors into readable messages
    private String getErrorMessage(
            RestClientException exception) {

        // Checks whether an HTTP error was received
        if (exception instanceof RestClientResponseException response) {

            // Retrieves the HTTP status code
            int status = response.getStatusCode().value();

            // Handles duplicate author IDs
            if (status == 409) {
                return "An author with this ID already exists.";
            }

            // Handles invalid author details
            if (status == 400) {
                return "Invalid author details. Please check the fields.";
            }

            // Handles missing author records
            if (status == 404) {
                return "The selected author was not found.";
            }
        }

        // Returns a generic backend error message
        return "Unable to complete the request. Please try again.";
    }

} // End of AuthorController