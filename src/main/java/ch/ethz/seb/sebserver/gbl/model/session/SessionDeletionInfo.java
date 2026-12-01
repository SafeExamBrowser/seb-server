package ch.ethz.seb.sebserver.gbl.model.session;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SessionDeletionInfo", description = "A session on the screen proctoring service, with the exam it belongs to.")
public record SessionDeletionInfo(
        @Schema(description = "The screen proctoring session.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("session") SessionInfo sessionInfo,
        @JsonProperty("groupName") String groupName,
        @Schema(description = "Name of the exam the session belongs to; absent if the screen proctoring service does not know the exam.", nullable = true) @JsonProperty("examName") String examName,
        @JsonProperty("examUUID") String examUUID,
        @JsonProperty("institutionId") Long institutionId,
        @Schema(description = "Number of screenshots of the session; absent if they could not be counted.", nullable = true) @JsonProperty("numberOfScreenshots") Long numberOfScreenshots
) {

    @JsonCreator
    public SessionDeletionInfo {}

    public SessionDeletionInfo withError(final Exception e) {
        if (e == null) {
            return this;
        }

        return new SessionDeletionInfo(
            this.sessionInfo.withError(e),
            this.groupName,
            this.examName,
            this.examUUID,
            this.institutionId,
            this.numberOfScreenshots
        );
    }
}
