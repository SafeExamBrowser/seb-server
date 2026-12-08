/*
 *  Copyright (c) 2019 ETH Zürich, IT Services
 *
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.weblayer.api;

import java.util.List;

import ch.ethz.seb.sebserver.gbl.api.API;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.SEBSettingsView;
import ch.ethz.seb.sebserver.webservice.WebserviceConfig;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.AuthorizationService;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import ch.ethz.seb.sebserver.webservice.servicelayer.sebconfig.SEBSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${sebserver.webservice.api.admin.endpoint}" + API.SEB_SETTINGS_TEMPLATE_ENDPOINT)
@Tag(name = "TemplateSEBSettings", description = "SEB settings of a configuration template (the SEB settings of an exam template).")
@SecurityRequirement(name = WebserviceConfig.SWAGGER_AUTH_ADMIN_API)
public class TemplateSEBSettingsController {

    private static final Logger log = LoggerFactory.getLogger(TemplateSEBSettingsController.class);

    private final SEBSettingsService sebSettingsService;
    private final AuthorizationService authorizationService;
    private final ConfigurationNodeDAO configurationNodeDAO;


    public TemplateSEBSettingsController(
            final SEBSettingsService sebSettingsService,
            final AuthorizationService authorizationService, 
            final ConfigurationNodeDAO configurationNodeDAO) {
        
        this.sebSettingsService = sebSettingsService;
        this.configurationNodeDAO = configurationNodeDAO;
        this.authorizationService = authorizationService;
    }

    @Operation(
            operationId = "getTemplateSEBSettings",
            summary = "Gets the SEB settings of one view of a configuration template.")
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SEBSettingsView getSEBSettings(
            @PathVariable(name =API.PARAM_MODEL_ID) final Long templateId,
            @RequestParam(name = SEBSettingsView.ATTR_VIEW_TYPE) final SEBSettingsView.ViewType viewType) {

        authorizationService.hasReadGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        return sebSettingsService
                .getSEBSettingsOfTemplate(templateId, viewType)
                .getOrThrow();
    }

    @Operation(
            operationId = "getTemplateSEBSettingsTableValues",
            summary = "Gets the rows of a SEB settings table of a configuration template.")
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.SEB_SETTINGS_TABLE_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<SEBSettingsView.TableRowValues> getTableValues(
            @PathVariable(name =API.PARAM_MODEL_ID) final Long templateId,
            @RequestParam(name = Domain.CONFIGURATION_ATTRIBUTE.ATTR_NAME) final String attributeName) {

        authorizationService.hasReadGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        return sebSettingsService
                .getTableValuesOfTemplate(templateId, attributeName)
                .getOrThrow();
    }

    @Operation(
            operationId = "saveTemplateSEBSettingsValue",
            summary = "Saves one SEB settings value of a configuration template, a single value or a table cell.")
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT,
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SEBSettingsView.Value saveSingleValue(
            @PathVariable(name =API.PARAM_MODEL_ID) final Long templateId,
            @RequestParam(name = Domain.CONFIGURATION_VALUE.ATTR_ID) final Long valueId,
            @RequestParam(name = Domain.CONFIGURATION_VALUE.ATTR_VALUE, required = false) final String value) {

        authorizationService.hasModifyGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        //System.out.println("************ save single value: " + value + " templateId: " + templateId + " valueId: " + valueId);
        
        return sebSettingsService
                .saveSingleValueForTemplate(templateId, valueId, value)
                .getOrThrow();
    }

    @Operation(
            operationId = "addTemplateSEBSettingsTableRow",
            summary = "Adds a row with the default values to a SEB settings table of a configuration template.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = { @Content(
                            mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
                            schema = @Schema(type = "object", requiredProperties = { Domain.CONFIGURATION_ATTRIBUTE.ATTR_NAME }),
                            schemaProperties = {
                                    @SchemaProperty(
                                            name = Domain.CONFIGURATION_ATTRIBUTE.ATTR_NAME,
                                            schema = @Schema(type = "string", description = "The name of the table attribute.")) }) }))
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT +
                    API.SEB_SETTINGS_TABLE_PATH_SEGMENT +
                    API.SEB_SETTINGS_TABLE_ROW_PATH_SEGMENT,
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SEBSettingsView.TableRowValues addNewTableRow(
            @PathVariable(name =API.PARAM_MODEL_ID) final Long templateId,
            @RequestParam(name = Domain.CONFIGURATION_ATTRIBUTE.ATTR_NAME) final String attributeName) {

        authorizationService.hasModifyGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        return sebSettingsService
                .addNewTableRowForTemplate(templateId, attributeName)
                .getOrThrow();
    }

    @Operation(
            operationId = "deleteTemplateSEBSettingsTableRow",
            summary = "Deletes a row of a SEB settings table of a configuration template and returns the rows left.")
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT +
                    API.SEB_SETTINGS_TABLE_PATH_SEGMENT +
                    API.SEB_SETTINGS_TABLE_ROW_PATH_SEGMENT,
            method = RequestMethod.DELETE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<SEBSettingsView.TableRowValues> deleteTableRow(
            @PathVariable(name =API.PARAM_MODEL_ID) final Long templateId,
            @RequestParam(name = Domain.CONFIGURATION_ATTRIBUTE.ATTR_NAME) final String attributeName,
            @RequestParam(name = Domain.CONFIGURATION_VALUE.ATTR_LIST_INDEX) final int index) {

        if (index < 0) {
            throw new APIMessage.APIMessageException(APIMessage.ErrorMessage.BAD_REQUEST.of("Negative row index not allowed"));
        }

        authorizationService.hasModifyGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        return sebSettingsService
                .deleteTableRowForTemplate(templateId, attributeName, index)
                .getOrThrow();
    }

    @Operation(
            operationId = "publishTemplateSEBSettings",
            summary = "Publishes the changed SEB settings of a configuration template.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The changes are published.")
    })
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT +
                    API.SEB_SETTINGS_PUBLISH,
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void publish(@PathVariable(name =API.PARAM_MODEL_ID) final Long templateId) {

        authorizationService.hasModifyGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        if (log.isDebugEnabled()) {
            log.debug("Publish SEB Settings changes for ExamTemplate: {}", templateId);
        }

        sebSettingsService
                .applySettingsForTemplate(templateId)
                .getOrThrow();
    }

    @Operation(
            operationId = "undoTemplateSEBSettingsChanges",
            summary = "Undoes the SEB settings changes of a configuration template since they were last published.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The changes are undone.")
    })
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT +
                    API.SEB_SETTINGS_UNDO,
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void undoChanges(@PathVariable(name =API.PARAM_MODEL_ID) final Long templateId) {

        authorizationService.hasModifyGrant(configurationNodeDAO.byPK(templateId).getOrThrow());

        if (log.isDebugEnabled()) {
            log.debug("Undo SEB Settings changes for ExamTemplate: {}", templateId);
        }

        sebSettingsService
                .undoSettingsForTemplate(templateId)
                .getOrThrow();
    }
}
