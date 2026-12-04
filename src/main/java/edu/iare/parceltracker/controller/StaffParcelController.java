package edu.iare.parceltracker.controller;

import edu.iare.parceltracker.dto.ParcelRegistrationForm;
import edu.iare.parceltracker.dto.StatusUpdateForm;
import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.ParcelStatus;
import edu.iare.parceltracker.model.RecipientType;
import edu.iare.parceltracker.service.ParcelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff/parcels")
public class StaffParcelController {

    private static final int PAGE_SIZE = 10;

    private final ParcelService parcelService;

    public StaffParcelController(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    @GetMapping
    public String listParcels(@RequestParam(name = "status", required = false) ParcelStatus status,
                              @RequestParam(name = "page", defaultValue = "0") int page,
                              Model model) {
        int safePage = Math.max(page, 0);
        PageRequest pageable = PageRequest.of(safePage, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Parcel> parcelPage = parcelService.listParcels(status, pageable);

        model.addAttribute("parcelPage", parcelPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("allStatuses", ParcelStatus.values());
        return "staff/parcel-list";
    }

    @GetMapping("/new")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("parcelForm")) {
            model.addAttribute("parcelForm", new ParcelRegistrationForm());
        }
        model.addAttribute("recipientTypes", RecipientType.values());
        return "staff/register-parcel";
    }

    @PostMapping("/new")
    public String registerParcel(@Valid @ModelAttribute("parcelForm") ParcelRegistrationForm form,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("recipientTypes", RecipientType.values());
            return "staff/register-parcel";
        }

        Parcel saved = parcelService.registerParcel(form, authentication.getName());
        return "redirect:/staff/parcels/confirmation/" + saved.getTrackingNumber();
    }

    @GetMapping("/confirmation/{trackingNumber}")
    public String showConfirmation(@PathVariable String trackingNumber, Model model) {
        Parcel parcel = parcelService.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcel not found"));
        model.addAttribute("parcel", parcel);
        return "staff/register-confirmation";
    }

    @PostMapping("/{trackingNumber}/status")
    public String updateStatus(@PathVariable String trackingNumber,
                               @Valid @ModelAttribute("statusUpdateForm") StatusUpdateForm form,
                               BindingResult bindingResult,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("statusError",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/parcels/" + trackingNumber;
        }

        try {
            parcelService.updateStatus(trackingNumber, form.getNewStatus(), form.getNote(), authentication.getName());
            redirectAttributes.addFlashAttribute("statusSuccess",
                    "Status updated to " + form.getNewStatus().getDisplayName() + ".");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("statusError", ex.getMessage());
        }

        return "redirect:/parcels/" + trackingNumber;
    }
}
