/*
 * Copyright (c) 2019 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.weblayer.api;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.dynamic.sql.SqlTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.ethz.seb.sebserver.gbl.api.API;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.api.POSTMapper;
import ch.ethz.seb.sebserver.gbl.api.authorization.PrivilegeType;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.Domain.EXAM;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.Page;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigCreationInfo;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.Configuration;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode.ConfigurationStatus;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode.ConfigurationType;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.SettingsPublished;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.TemplateAttribute;
import ch.ethz.seb.sebserver.gbl.model.user.UserLogActivityType;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.gbl.util.SizeLimitedInputStream;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationNodeRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.servicelayer.PaginationService;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.AuthorizationService;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.UserService;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.impl.SEBServerUser;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.BulkActionService;
import ch.ethz.seb.sebserver.webservice.servicelayer.sebconfig.ExamConfigService;
import ch.ethz.seb.sebserver.webservice.servicelayer.sebconfig.ExamConfigTemplateService;
import ch.ethz.seb.sebserver.webservice.servicelayer.session.ExamConfigUpdateService;
import ch.ethz.seb.sebserver.webservice.servicelayer.validation.BeanValidationService;
import ch.ethz.seb.sebserver.webservice.WebserviceConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("${sebserver.webservice.api.admin.endpoint}" + API.CONFIGURATION_NODE_ENDPOINT)
@Tag(name = "ConfigurationNode", description = "Configuration node (exam configuration and configuration template) administration endpoints.")
@SecurityRequirement(name = WebserviceConfig.SWAGGER_AUTH_ADMIN_API)
public class ConfigurationNodeController extends EntityController<ConfigurationNode, ConfigurationNode> {

    private static final Logger log = LoggerFactory.getLogger(ConfigurationNodeController.class);

    /** Maximum size of an uploaded SEB settings file. Real SEB settings files are far smaller. */
    private static final long MAX_IMPORT_FILE_SIZE = 10L * 1024 * 1024;

    private final ConfigurationNodeDAO configurationNodeDAO;
    private final ConfigurationDAO configurationDAO;
    private final ExamConfigurationMapDAO examConfigurationMapDAO;
    private final ViewDAO viewDAO;
    private final OrientationDAO orientationDAO;
    private final ExamConfigService sebExamConfigService;
    private final ExamConfigUpdateService examConfigUpdateService;
    private final ExamConfigTemplateService sebExamConfigTemplateService;
    private final ConfigurationValueDAO configurationValueDAO;

    protected ConfigurationNodeController(
            final AuthorizationService authorization,
            final BulkActionService bulkActionService,
            final ConfigurationNodeDAO entityDAO,
            final UserActivityLogDAO userActivityLogDAO,
            final ExamConfigurationMapDAO examConfigurationMapDAO,
            final PaginationService paginationService,
            final BeanValidationService beanValidationService,
            final ConfigurationDAO configurationDAO,
            final ViewDAO viewDAO,
            final OrientationDAO orientationDAO,
            final ExamConfigService sebExamConfigService,
            final ExamConfigUpdateService examConfigUpdateService,
            final ExamConfigTemplateService sebExamConfigTemplateService,
            final ConfigurationValueDAO configurationValueDAO) {

        super(authorization,
                bulkActionService,
                entityDAO,
                userActivityLogDAO,
                paginationService,
                beanValidationService);

        this.configurationDAO = configurationDAO;
        this.configurationNodeDAO = entityDAO;
        this.examConfigurationMapDAO = examConfigurationMapDAO;
        this.viewDAO = viewDAO;
        this.orientationDAO = orientationDAO;
        this.sebExamConfigService = sebExamConfigService;
        this.examConfigUpdateService = examConfigUpdateService;
        this.sebExamConfigTemplateService = sebExamConfigTemplateService;
        this.configurationValueDAO = configurationValueDAO;
    }

    @Override
    protected ConfigurationNode createNew(final POSTMapper postParams) {
        final Long institutionId = postParams.getLong(API.PARAM_INSTITUTION_ID);
        final SEBServerUser currentUser = this.authorization.getUserService().getCurrentUser();
        postParams.putIfAbsent(EXAM.ATTR_OWNER, currentUser.uuid());
        return new ConfigurationNode(institutionId, postParams);
    }

    @Override
    protected SqlTable getSQLTableOfEntity() {
        return ConfigurationNodeRecordDynamicSqlSupport.configurationNodeRecord;
    }

    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_FOLLOWUP_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Configuration getFollowup(@PathVariable final Long modelId) {

        this.entityDAO
                .byPK(modelId)
                .flatMap(this::checkModifyAccess)
                .getOrThrow();

        return this.configurationDAO
                .getFollowupConfiguration(modelId)
                .getOrThrow();
    }

    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_SETTINGS_PUBLISHED_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SettingsPublished settingsPublished(
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @PathVariable final Long modelId) {

        this.entityDAO
                .byPK(modelId)
                .flatMap(this::checkReadAccess)
                .getOrThrow();

        return this.sebExamConfigService.hasUnpublishedChanged(institutionId, modelId)
                .map(flag -> new SettingsPublished(!flag))
                .getOrThrow();
    }

    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_RESET_TO_TEMPLATE_PATH_SEGMENT,
            method = RequestMethod.PATCH,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ConfigurationNode resetToTemplateValues(@PathVariable final String modelId) {
        return this.entityDAO
                .byModelId(modelId)
                .flatMap(this.authorization::checkModify)
                .flatMap(this.sebExamConfigService::resetToTemplateSettings)
                .flatMap(super::logModify)
                .map(node -> {
                    this.examConfigUpdateService
                            .processExamConfigurationChange(node.id)
                            .getOrThrow();
                    return node;
                })
                .getOrThrow();
    }

    @RequestMapping(
            path = API.CONFIGURATION_COPY_PATH_SEGMENT,
            method = RequestMethod.PUT,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ConfigurationNode copyConfiguration(
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @Valid @RequestBody final ConfigCreationInfo copyInfo) {

        this.entityDAO
                .byPK(copyInfo.configurationNodeId)
                .flatMap(this.authorization::checkWrite)
                .getOrThrow();
        this.checkWritePrivilege(institutionId);

        final SEBServerUser currentUser = this.authorization
                .getUserService()
                .getCurrentUser();

        return this.configurationNodeDAO.createCopy(
                institutionId,
                currentUser.getUserInfo().uuid,
                copyInfo)
                .map(config -> {
                    if (config.type == ConfigurationType.TEMPLATE) {
                        return this.createTemplate(config);
                    } else {
                        return config;
                    }
                })
                .getOrThrow();
    }

    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_CONFIG_KEY_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ConfigKey getConfigKey(
            @PathVariable final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @RequestParam(
                    name = API.PARAM_FOLLOWUP,
                    required = false,
                    defaultValue = "false") final Boolean followup) {

        this.entityDAO.byPK(modelId)
                .flatMap(this.authorization::checkRead)
                .getOrThrow();

        final String configKey = this.sebExamConfigService
                .generateConfigKey(institutionId, modelId, BooleanUtils.toBoolean(followup))
                .getOrThrow();

        return new ConfigKey(configKey);
    }

    @Operation(
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "The SEB settings of the configuration as a plain XML SEB settings file.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary"))))
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_SEB_SETTINGS_DOWNLOAD_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadPlainXMLConfig(
            @PathVariable final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            final HttpServletResponse response) throws IOException {

        this.entityDAO.byPK(modelId)
                .flatMap(this.authorization::checkRead)
                .flatMap(this.userActivityLogDAO::logExport)
                .getOrThrow();

        final ServletOutputStream outputStream = response.getOutputStream();

        try {

            this.sebExamConfigService.exportPlainXML(
                    outputStream,
                    institutionId,
                    modelId,
                    true);

            response.setStatus(HttpStatus.OK.value());
        } catch (final Exception e) {
            log.error("Unexpected error while trying to downstream exam config: ", e);
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        } finally {
            outputStream.flush();
            outputStream.close();
        }
    }

    @RequestMapping(
            path = API.CONFIGURATION_IMPORT_PATH_SEGMENT,
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Deprecated(since = "3.0")
    public Configuration importExamConfig(
            @RequestHeader(name = Domain.CONFIGURATION_NODE.ATTR_NAME, required = false) final String name,
            @RequestHeader(name = Domain.CONFIGURATION_NODE.ATTR_DESCRIPTION,
                    required = false) final String description,
            @RequestHeader(name = Domain.CONFIGURATION_NODE.ATTR_TEMPLATE_ID, required = false) final String templateId,
            @RequestHeader(name = API.IMPORT_PASSWORD_ATTR_NAME, required = false) final String password,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            final HttpServletRequest request) throws IOException {

        this.checkModifyPrivilege(institutionId);

        final SEBServerUser currentUser = this.authorization.getUserService().getCurrentUser();
        final ConfigurationNode configurationNode = new ConfigurationNode(
                null,
                institutionId,
                StringUtils.isNotBlank(templateId) ? Long.parseLong(templateId) : null,
                name,
                description,
                ConfigurationType.EXAM_CONFIG,
                currentUser.uuid(),
                ConfigurationStatus.CONSTRUCTION,
                null, null, null);

        final Configuration followup = this.beanValidationService.validateBean(configurationNode)
                .flatMap(this.entityDAO::createNew)
                .flatMap(this.configurationDAO::getFollowupConfiguration)
                .getOrThrow();

        final Result<Configuration> doImport = doImport(password, request, followup);
        if (doImport.hasError()) {

            // rollback of the new configuration
            this.configurationNodeDAO.delete(new HashSet<>(List.of(new EntityKey(
                    followup.configurationNodeId,
                    EntityType.CONFIGURATION_NODE))));
        }

        final Configuration config = doImport.getOrThrow();

        // user log
        this.configurationNodeDAO.byPK(config.configurationNodeId)
                .onSuccess(node -> this.userActivityLogDAO.logImport(
                        request.getHeader(API.IMPORT_FILE_ATTR_NAME),
                        node));

        return this.configurationDAO
                .saveToHistory(config.configurationNodeId)
                .getOrThrow();
    }

    @Operation(
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary"))),
            // read from the request for the user activity log, so it is no method parameter
            parameters = @Parameter(
                    in = ParameterIn.HEADER,
                    name = API.IMPORT_FILE_ATTR_NAME,
                    description = "File name of the imported SEB settings file.",
                    schema = @Schema(type = "string")))
    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_IMPORT_PATH_SEGMENT,
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Configuration importExamConfigOnExistingConfig(
            @PathVariable final Long modelId,
            @Parameter(
                    in = ParameterIn.HEADER,
                    description = "Password of a password protected SEB settings file.") @RequestHeader(
                            name = API.IMPORT_PASSWORD_ATTR_NAME,
                            required = false) final String password,
            @Parameter(
                    in = ParameterIn.HEADER,
                    description = "Quit password the configuration gets after the import.") @RequestHeader(
                            name = API.QUIT_PASSWORD_ATTR_NAME,
                            required = false) final String quitPassword,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            final HttpServletRequest request) throws IOException {

        this.entityDAO.byPK(modelId)
                .flatMap(this.authorization::checkModify)
                .getOrThrow();

        final Configuration newConfig = this.configurationDAO
                .getFollowupConfiguration(modelId)
                .getOrThrow();

        final Result<Configuration> doImport = doImport(password, request, newConfig)
                .onSuccess(node -> this.userActivityLogDAO.logImport(
                        request.getHeader(API.IMPORT_FILE_ATTR_NAME),
                        node));

        if (doImport.hasError()) {
            // rollback of the existing values
            this.configurationDAO.undo(newConfig.configurationNodeId);
        } else {
            // reset quit password
            this.entityDAO
                    .byPK(modelId)
                    .flatMap(configNode ->this.sebExamConfigService.setQuitPassword(configNode, quitPassword))
                    .onError(error -> log.error("Failed to reset quit password from imported config: {}", error.getMessage()));
        }

        return doImport
                .getOrThrow();
    }

    @RequestMapping(
            path = API.MODEL_ID_VAR_PATH_SEGMENT + API.CONFIGURATION_SET_QUIT_PWD_PATH_SEGMENT,
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ConfigurationNode setQuitPassword(
            @PathVariable final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @RequestParam(name = API.QUIT_PASSWORD_ATTR_NAME, required = false) final String quitPassword) {

        return this.entityDAO.byPK(modelId)
                .flatMap(this.authorization::checkModify)
                .flatMap(configNode ->this.sebExamConfigService.setQuitPassword(configNode, quitPassword))
                .getOrThrow();
    }

    @RequestMapping(
            path = API.PARENT_MODEL_ID_VAR_PATH_SEGMENT + API.TEMPLATE_ATTRIBUTE_ENDPOINT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TemplateAttribute> getTemplateAttributePage(
            @PathVariable(name = API.PARAM_PARENT_MODEL_ID, required = true) final Long parentModelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @RequestParam(name = Page.ATTR_PAGE_NUMBER, required = false) final Integer pageNumber,
            @RequestParam(name = Page.ATTR_PAGE_SIZE, required = false) final Integer pageSize,
            @RequestParam(name = Page.ATTR_SORT, required = false) final String sort,
            @RequestParam final MultiValueMap<String, String> allRequestParams,
            final HttpServletRequest request) {

        // at least current user must have read access for specified entity type within its own institution
        checkReadPrivilege(institutionId);

        final FilterMap filterMap = new FilterMap(allRequestParams, request.getQueryString());

        // if current user has no read access for specified entity type within other institution
        // then the current users institutionId is put as a SQL filter criteria attribute to extends query performance
        if (!this.authorization.hasGrant(PrivilegeType.READ, getGrantEntityType())) {
            filterMap.putIfAbsent(API.PARAM_INSTITUTION_ID, String.valueOf(institutionId));
        }

        final List<TemplateAttribute> attrs = this.sebExamConfigTemplateService
                .getTemplateAttributes(
                        institutionId,
                        parentModelId,
                        sort,
                        filterMap)
                .getOrThrow();

        final int start = (this.paginationService.getPageNumber(pageNumber) - 1) *
                this.paginationService.getPageSize(pageSize);
        int end = start + this.paginationService.getPageSize(pageSize);
        if (attrs.size() < end) {
            end = attrs.size();
        }
        int numOfPages = attrs.size() / this.paginationService.getPageSize(pageSize);
        if (attrs.size() % this.paginationService.getPageSize(pageSize) != 0) {
            numOfPages++;
        }

        final List<TemplateAttribute> subList = attrs.subList(start, end);

        return new Page<>(
                numOfPages,
                this.paginationService.getPageNumber(pageNumber),
                (pageSize != null) ? pageSize : subList.size(),
                sort,
                subList);
    }

    @RequestMapping(
            path = API.PARENT_MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_ENDPOINT
                    + API.MODEL_ID_VAR_PATH_SEGMENT,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public TemplateAttribute getTemplateAttribute(
            @PathVariable(name = API.PARAM_PARENT_MODEL_ID, required = true) final Long parentModelId,
            @PathVariable(name = API.PARAM_MODEL_ID, required = true) final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId) {

        // at least current user must have read access for specified entity type within its own institution
        checkReadPrivilege(institutionId);
        return this.sebExamConfigTemplateService
                .getAttribute(
                        institutionId,
                        parentModelId,
                        modelId)
                .getOrThrow();
    }

    @RequestMapping(
            path = API.PARENT_MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_ENDPOINT
                    + API.MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_RESET_VALUES,
            method = RequestMethod.PATCH,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public TemplateAttribute resetTemplateAttributeValues(
            @PathVariable(name = API.PARAM_PARENT_MODEL_ID, required = true) final Long parentModelId,
            @PathVariable(name = API.PARAM_MODEL_ID, required = true) final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId) {

        checkModifyPrivilege(institutionId);
        return this.sebExamConfigTemplateService
                .setDefaultValues(
                        institutionId,
                        parentModelId,
                        modelId)
                .flatMap(entity -> this.userActivityLogDAO.log(UserLogActivityType.MODIFY, entity))
                .getOrThrow();
    }

    @RequestMapping(
            path = API.PARENT_MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_ENDPOINT
                    + API.MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_ATTACH_DEFAULT_ORIENTATION,
            method = RequestMethod.PATCH,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Deprecated(since = "3.0")
    public TemplateAttribute attachDefaultTemplateAttributeOrientation(
            @PathVariable(name = API.PARAM_PARENT_MODEL_ID, required = true) final Long parentModelId,
            @PathVariable(name = API.PARAM_MODEL_ID, required = true) final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId,
            @RequestParam(name = API.PARAM_VIEW_ID, required = false) final Long viewId) {

        checkModifyPrivilege(institutionId);

        return this.sebExamConfigTemplateService
                .attachDefaultOrientation(
                        institutionId,
                        parentModelId,
                        modelId,
                        viewId)
                .flatMap(entity -> this.userActivityLogDAO.log(UserLogActivityType.MODIFY, entity))
                .getOrThrow();
    }

    @RequestMapping(
            path = API.PARENT_MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_ENDPOINT
                    + API.MODEL_ID_VAR_PATH_SEGMENT
                    + API.TEMPLATE_ATTRIBUTE_REMOVE_ORIENTATION,
            method = RequestMethod.PATCH,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public TemplateAttribute removeTemplateAttributeOrientation(
            @PathVariable(name = API.PARAM_PARENT_MODEL_ID, required = true) final Long parentModelId,
            @PathVariable(name = API.PARAM_MODEL_ID, required = true) final Long modelId,
            @RequestParam(
                    name = API.PARAM_INSTITUTION_ID,
                    required = true,
                    defaultValue = UserService.USERS_INSTITUTION_AS_DEFAULT) final Long institutionId) {

        checkModifyPrivilege(institutionId);
        return this.sebExamConfigTemplateService
                .removeOrientation(
                        institutionId,
                        parentModelId,
                        modelId)
                .flatMap(entity -> this.userActivityLogDAO.log(UserLogActivityType.MODIFY, entity))
                .getOrThrow();
    }

    @Override
    protected Result<ConfigurationNode> validForSave(final ConfigurationNode entity) {
        return this.sebExamConfigService.checkSaveConsistency(entity);
    }

    @Override
    protected Result<ConfigurationNode> validForDelete(final ConfigurationNode entity) {
        return Result.tryCatch(() -> {
            if (!this.examConfigurationMapDAO.checkNoActiveExamReferences(entity.id).getOr(false)) {
                throw new APIMessageException(
                        APIMessage.ErrorMessage.INTEGRITY_VALIDATION
                                .of("Exam configuration has references to at least one upcoming or running exam."));
            }

            return entity;
        });
    }

    @Override
    protected Result<ConfigurationNode> notifyCreated(final ConfigurationNode entity) {
        return super.notifyCreated(entity)
                .map(this::createTemplate);
    }

    private ConfigurationNode createTemplate(final ConfigurationNode node) {
        if (node.type == ConfigurationType.TEMPLATE) {
            // create views and orientations for node
            return this.viewDAO.copyDefaultViewsForTemplate(node)
                    .flatMap(viewMapping -> this.orientationDAO.copyDefaultOrientationsForTemplate(
                            node,
                            viewMapping))
                    .getOrThrow();
        }
        return node;
    }

    private Result<Configuration> doImport(
            final String password,
            final HttpServletRequest request,
            final Configuration configuration) throws IOException {

        final InputStream inputStream = new BufferedInputStream(
                new SizeLimitedInputStream(request.getInputStream(), MAX_IMPORT_FILE_SIZE));
        try {

            final Configuration result = this.sebExamConfigService.importFromSEBFile(
                    configuration,
                    inputStream,
                    password)
                    .getOrThrow();

            processPostImport(result);

            return Result.of(result);

        } catch (final Exception e) {
            IOUtils.closeQuietly(inputStream);
            return Result.ofError(e);
        }
    }

    private void processPostImport(final Configuration config) {
        this.configurationValueDAO.applyIgnoreSEBService(config.institutionId, config.id);
    }

}
