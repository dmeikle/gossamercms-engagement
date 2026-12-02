package com.gossamercms.contact.adapters.inbound;


import com.gossamercms.contact.dtos.ContactFormDto;
import com.gossamercms.contact.dtos.ContactFormFieldDto;
import com.gossamercms.contact.dtos.requests.ContactFormRequest;
import com.gossamercms.contact.dtos.responses.AdminContactFormListResponse;
import com.gossamercms.contact.dtos.responses.AdminContactFormResponse;
import com.gossamercms.contact.dtos.responses.ContactFormFieldResponse;
import com.gossamercms.contact.dtos.responses.ContactFormResponse;
import com.gossamercms.contact.handlers.ContactFormFieldsHandler;
import com.gossamercms.contact.handlers.ContactFormsHandler;
import com.gossamercms.contact.models.ContactForm;
import com.gossamercms.mvc.controllers.BaseController;
import com.gossamercms.mvc.data.ListResultset;
import com.gossamercms.mvc.data.QueryOptions;
import com.gossamercms.mvc.http.ApiResponse;
import com.gossamercms.mvc.jwt.CurrentJwtUser;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/admin/contact-forms")
public class AdminContactFormsController extends BaseController<ContactForm, ContactFormDto, ContactFormRequest, AdminContactFormResponse, AdminContactFormListResponse> {

    private final ContactFormFieldsHandler fieldsHandler;

    public AdminContactFormsController(ContactFormsHandler handler, ContactFormFieldsHandler fieldsHandler) {
        super(handler, AdminContactFormListResponse.class);
        this.fieldsHandler = fieldsHandler;
    }

    @Override
    protected ContactFormDto toDto(ContactFormRequest request) {
        return ContactFormDto.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .status(request.getStatus())
                .successMessage(request.getSuccessMessage())
                .notificationRecipients(request.getNotificationRecipients())
                .sendConfirmationEmail(request.getSendConfirmationEmail())
                .confirmationEmailSubject(request.getConfirmationEmailSubject())
                .confirmationEmailTemplate(request.getConfirmationEmailTemplate())
                .allowAttachments(request.getAllowAttachments())
                .maximumAttachments(request.getMaximumAttachments())
                .maximumAttachmentSize(request.getMaximumAttachmentSize())
                .settings(request.getSettings())
                .build();
    }

    @Override
    protected AdminContactFormResponse toResponse(ContactFormDto dto) {
        return AdminContactFormResponse.builder()
                .id(dto.getId())
                .name(dto.getName())
                .slug(dto.getSlug())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .successMessage(dto.getSuccessMessage())
                .notificationRecipients(dto.getNotificationRecipients())
                .sendConfirmationEmail(dto.getSendConfirmationEmail())
                .confirmationEmailSubject(dto.getConfirmationEmailSubject())
                .confirmationEmailTemplate(dto.getConfirmationEmailTemplate())
                .allowAttachments(dto.getAllowAttachments())
                .maximumAttachments(dto.getMaximumAttachments())
                .maximumAttachmentSize(dto.getMaximumAttachmentSize())
                .settings(dto.getSettings())
                .build();
    }

    @GetMapping("/list")
    public ApiResponse<ListResultset<AdminContactFormListResponse>> getAllList(
            CurrentJwtUser jwtUser,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size,
            @RequestParam Map<String, Object> params) {
        return ApiResponse.ok(handler.getAll(
                QueryOptions.of(page, size, params, Map.of()),
                AdminContactFormListResponse.class));
    }


    @GetMapping("/draw/{contactForm}")
    public ApiResponse<ContactFormResponse> getBySlug(@PathVariable("contactForm") ContactFormDto existing) {

        ListResultset<ContactFormFieldDto> fields = fieldsHandler.getAll(QueryOptions.builder()
                .filters(Map.of("contactFormId", existing.getId()))
                .build());

        ContactFormResponse response = ContactFormResponse.builder()
                .name(existing.getName())
                .slug(existing.getSlug())
                .description(existing.getDescription())
                .allowAttachments(existing.getAllowAttachments())
                .maximumAttachments(existing.getMaximumAttachments())
                .maximumAttachmentSize(existing.getMaximumAttachmentSize())
                .build();
        response.setFields(fields.list().stream().map(field -> ContactFormFieldResponse.builder()
                .name(field.getName())
                .label(field.getLabel())
                .type(field.getType())
                .placeholder(field.getPlaceholder())
                .helpText(field.getHelpText())
                .defaultValue(field.getDefaultValue())
                .isRequired(field.getIsRequired())
                .isVisible(field.getIsVisible())
                .isActive(field.getIsActive())
                .sortOrder(field.getSortOrder())
                .options(field.getOptions())
                .validation(field.getValidation())
                .build()).toList());

        return ApiResponse.ok(response);
    }
}
