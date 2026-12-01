package ch.ethz.seb.sebserver.gbl.model.session;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Collection;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SessionDeletionReport", description = "The sessions matching a search name: the ones a deletion would delete, or, as the result of a deletion, the ones it deleted.")
public record SessionDeletionReport(
        @Schema(description = "Search name the report was made for.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty(ATTR_SEARCH_NAME) String searchName,
        @Schema(description = "Only sessions older than this time are included; unix timestamp in milliseconds.", nullable = true) @JsonProperty(ATTR_DELETE_DUE_TIME) Long deleteDueTime,
        @Schema(description = "SEB client connections on SEB Server.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("sebServerDeletions") Collection<SessionInfo> sebServerDeletions,
        @Schema(description = "Sessions on the screen proctoring service.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("spsDeletions") Collection<SessionDeletionInfo> spsDeletions
) {

    public static final String ATTR_SEARCH_NAME = "searchName";
    public static final String ATTR_DELETE_DUE_TIME = "deleteDueTime";
    public static final String ATTR_EXCLUDE_LIST = "excludes";

    @JsonCreator
    public SessionDeletionReport {}
}
