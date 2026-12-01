package ch.ethz.seb.sebserver.gbl.model.session;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SessionInfo", description = "A student session: a SEB client connection on SEB Server or a session on the screen proctoring service.")
public record SessionInfo (
        @Schema(description = "Session identifier: the connection token on SEB Server, the session UUID on the screen proctoring service.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("uuid") String uuid,
        @Schema(description = "Session name, usually the student's username. The search name is matched against it.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("clientName") String clientName,
        @JsonProperty("clientIp") String clientIP,
        @JsonProperty("clientMachineName") String clientMachineName,
        @JsonProperty("clientOsName") String clientOSName,
        @JsonProperty("clientVersion") String clientVersion,
        @Schema(description = "Creation time of the session; unix timestamp in milliseconds.", requiredMode = Schema.RequiredMode.REQUIRED) @JsonProperty("creationTime") Long creationTime,
        @JsonProperty("terminationTime") Long terminationTime,
        @Schema(description = "Why the session could not be deleted; only set in the result of a deletion.", nullable = true) @JsonProperty("error") String error
) {

    @JsonCreator
    public SessionInfo {}

    public SessionInfo withError(final Exception e) {
        if (e == null) {
            return this;
        }

        return new SessionInfo(
                this.uuid(),
                this.clientName(),
                this.clientIP(),
                this.clientMachineName(),
                this.clientOSName(),
                this.clientVersion(),
                this.creationTime(),
                this.terminationTime(),
                e.getMessage());
    }
}
