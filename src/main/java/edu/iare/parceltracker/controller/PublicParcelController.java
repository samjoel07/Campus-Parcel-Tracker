package edu.iare.parceltracker.controller;

import edu.iare.parceltracker.dto.StatusUpdateForm;
import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.StatusHistory;
import edu.iare.parceltracker.service.ParcelService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class PublicParcelController {

    private final ParcelService parcelService;

    public PublicParcelController(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("query", "");
        model.addAttribute("searched", false);
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", required = false) String query, Model model) {
        String trimmed = (query != null) ? query.trim() : "";
        model.addAttribute("query", trimmed);

        if (trimmed.isEmpty()) {
            model.addAttribute("searched", false);
            model.addAttribute("searchError", "Please enter a tracking number, recipient name, or ID to search.");
            return "index";
        }

        List<Parcel> results = parcelService.searchPublic(trimmed);
        model.addAttribute("searched", true);
        model.addAttribute("results", results);
        return "index";
    }

    @GetMapping("/parcels/{trackingNumber}")
    public String parcelDetails(@PathVariable String trackingNumber,
                                Authentication authentication,
                                Model model) {
        Parcel parcel = parcelService.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcel not found"));

        List<StatusHistory> history = parcelService.getHistoryForParcel(parcel.getId());
        boolean isStaff = isAuthenticatedStaff(authentication);

        model.addAttribute("parcel", parcel);
        model.addAttribute("history", history);
        model.addAttribute("isStaff", isStaff);

        if (isStaff) {
            if (!model.containsAttribute("statusUpdateForm")) {
                model.addAttribute("statusUpdateForm", new StatusUpdateForm());
            }
            model.addAttribute("allowedNextStatuses", parcel.getStatus().getAllowedNextStatuses());
        }

        return "parcel-details";
    }

    private boolean isAuthenticatedStaff(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"));
    }
}
