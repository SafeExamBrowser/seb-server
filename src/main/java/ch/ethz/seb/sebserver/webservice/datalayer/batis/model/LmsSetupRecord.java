package ch.ethz.seb.sebserver.webservice.datalayer.batis.model;

import jakarta.annotation.Generated;

public class LmsSetupRecord {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.institution_id")
    private Long institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.name")
    private String name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_type")
    private String lmsType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_url")
    private String lmsUrl;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientname")
    private String lmsClientname;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientsecret")
    private String lmsClientsecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_rest_api_token")
    private String lmsRestApiToken;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_host")
    private String lmsProxyHost;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_port")
    private Integer lmsProxyPort;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_username")
    private String lmsProxyAuthUsername;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_secret")
    private String lmsProxyAuthSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.update_time")
    private Long updateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.active")
    private Integer active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.connection_id")
    private String connectionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.integration_active")
    private Integer integrationActive;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: lms_setup")
    public LmsSetupRecord(Long id, Long institutionId, String name, String lmsType, String lmsUrl, String lmsClientname, String lmsClientsecret, String lmsRestApiToken, String lmsProxyHost, Integer lmsProxyPort, String lmsProxyAuthUsername, String lmsProxyAuthSecret, Long updateTime, Integer active, String connectionId, Integer integrationActive) {
        this.id = id;
        this.institutionId = institutionId;
        this.name = name;
        this.lmsType = lmsType;
        this.lmsUrl = lmsUrl;
        this.lmsClientname = lmsClientname;
        this.lmsClientsecret = lmsClientsecret;
        this.lmsRestApiToken = lmsRestApiToken;
        this.lmsProxyHost = lmsProxyHost;
        this.lmsProxyPort = lmsProxyPort;
        this.lmsProxyAuthUsername = lmsProxyAuthUsername;
        this.lmsProxyAuthSecret = lmsProxyAuthSecret;
        this.updateTime = updateTime;
        this.active = active;
        this.connectionId = connectionId;
        this.integrationActive = integrationActive;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: lms_setup")
    public LmsSetupRecord() {
        super();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.institution_id")
    public Long getInstitutionId() {
        return institutionId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.institution_id")
    public void setInstitutionId(Long institutionId) {
        this.institutionId = institutionId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.name")
    public String getName() {
        return name;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.name")
    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_type")
    public String getLmsType() {
        return lmsType;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_type")
    public void setLmsType(String lmsType) {
        this.lmsType = lmsType == null ? null : lmsType.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_url")
    public String getLmsUrl() {
        return lmsUrl;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_url")
    public void setLmsUrl(String lmsUrl) {
        this.lmsUrl = lmsUrl == null ? null : lmsUrl.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientname")
    public String getLmsClientname() {
        return lmsClientname;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientname")
    public void setLmsClientname(String lmsClientname) {
        this.lmsClientname = lmsClientname == null ? null : lmsClientname.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientsecret")
    public String getLmsClientsecret() {
        return lmsClientsecret;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_clientsecret")
    public void setLmsClientsecret(String lmsClientsecret) {
        this.lmsClientsecret = lmsClientsecret == null ? null : lmsClientsecret.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_rest_api_token")
    public String getLmsRestApiToken() {
        return lmsRestApiToken;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_rest_api_token")
    public void setLmsRestApiToken(String lmsRestApiToken) {
        this.lmsRestApiToken = lmsRestApiToken == null ? null : lmsRestApiToken.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_host")
    public String getLmsProxyHost() {
        return lmsProxyHost;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_host")
    public void setLmsProxyHost(String lmsProxyHost) {
        this.lmsProxyHost = lmsProxyHost == null ? null : lmsProxyHost.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_port")
    public Integer getLmsProxyPort() {
        return lmsProxyPort;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_port")
    public void setLmsProxyPort(Integer lmsProxyPort) {
        this.lmsProxyPort = lmsProxyPort;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_username")
    public String getLmsProxyAuthUsername() {
        return lmsProxyAuthUsername;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_username")
    public void setLmsProxyAuthUsername(String lmsProxyAuthUsername) {
        this.lmsProxyAuthUsername = lmsProxyAuthUsername == null ? null : lmsProxyAuthUsername.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_secret")
    public String getLmsProxyAuthSecret() {
        return lmsProxyAuthSecret;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.lms_proxy_auth_secret")
    public void setLmsProxyAuthSecret(String lmsProxyAuthSecret) {
        this.lmsProxyAuthSecret = lmsProxyAuthSecret == null ? null : lmsProxyAuthSecret.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.update_time")
    public Long getUpdateTime() {
        return updateTime;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.update_time")
    public void setUpdateTime(Long updateTime) {
        this.updateTime = updateTime;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.active")
    public Integer getActive() {
        return active;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.active")
    public void setActive(Integer active) {
        this.active = active;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.connection_id")
    public String getConnectionId() {
        return connectionId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source field: lms_setup.connection_id")
    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId == null ? null : connectionId.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.integration_active")
    public Integer getIntegrationActive() {
        return integrationActive;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.integration_active")
    public void setIntegrationActive(Integer integrationActive) {
        this.integrationActive = integrationActive;
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", institutionId=").append(institutionId);
        sb.append(", name=").append(name);
        sb.append(", lmsType=").append(lmsType);
        sb.append(", lmsUrl=").append(lmsUrl);
        sb.append(", lmsClientname=").append(lmsClientname);
        sb.append(", lmsClientsecret=").append(lmsClientsecret);
        sb.append(", lmsRestApiToken=").append(lmsRestApiToken);
        sb.append(", lmsProxyHost=").append(lmsProxyHost);
        sb.append(", lmsProxyPort=").append(lmsProxyPort);
        sb.append(", lmsProxyAuthUsername=").append(lmsProxyAuthUsername);
        sb.append(", lmsProxyAuthSecret=").append(lmsProxyAuthSecret);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", active=").append(active);
        sb.append(", connectionId=").append(connectionId);
        sb.append(", integrationActive=").append(integrationActive);
        sb.append("]");
        return sb.toString();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        LmsSetupRecord other = (LmsSetupRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getInstitutionId() == null ? other.getInstitutionId() == null : this.getInstitutionId().equals(other.getInstitutionId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getLmsType() == null ? other.getLmsType() == null : this.getLmsType().equals(other.getLmsType()))
            && (this.getLmsUrl() == null ? other.getLmsUrl() == null : this.getLmsUrl().equals(other.getLmsUrl()))
            && (this.getLmsClientname() == null ? other.getLmsClientname() == null : this.getLmsClientname().equals(other.getLmsClientname()))
            && (this.getLmsClientsecret() == null ? other.getLmsClientsecret() == null : this.getLmsClientsecret().equals(other.getLmsClientsecret()))
            && (this.getLmsRestApiToken() == null ? other.getLmsRestApiToken() == null : this.getLmsRestApiToken().equals(other.getLmsRestApiToken()))
            && (this.getLmsProxyHost() == null ? other.getLmsProxyHost() == null : this.getLmsProxyHost().equals(other.getLmsProxyHost()))
            && (this.getLmsProxyPort() == null ? other.getLmsProxyPort() == null : this.getLmsProxyPort().equals(other.getLmsProxyPort()))
            && (this.getLmsProxyAuthUsername() == null ? other.getLmsProxyAuthUsername() == null : this.getLmsProxyAuthUsername().equals(other.getLmsProxyAuthUsername()))
            && (this.getLmsProxyAuthSecret() == null ? other.getLmsProxyAuthSecret() == null : this.getLmsProxyAuthSecret().equals(other.getLmsProxyAuthSecret()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getActive() == null ? other.getActive() == null : this.getActive().equals(other.getActive()))
            && (this.getConnectionId() == null ? other.getConnectionId() == null : this.getConnectionId().equals(other.getConnectionId()))
            && (this.getIntegrationActive() == null ? other.getIntegrationActive() == null : this.getIntegrationActive().equals(other.getIntegrationActive()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getInstitutionId() == null) ? 0 : getInstitutionId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getLmsType() == null) ? 0 : getLmsType().hashCode());
        result = prime * result + ((getLmsUrl() == null) ? 0 : getLmsUrl().hashCode());
        result = prime * result + ((getLmsClientname() == null) ? 0 : getLmsClientname().hashCode());
        result = prime * result + ((getLmsClientsecret() == null) ? 0 : getLmsClientsecret().hashCode());
        result = prime * result + ((getLmsRestApiToken() == null) ? 0 : getLmsRestApiToken().hashCode());
        result = prime * result + ((getLmsProxyHost() == null) ? 0 : getLmsProxyHost().hashCode());
        result = prime * result + ((getLmsProxyPort() == null) ? 0 : getLmsProxyPort().hashCode());
        result = prime * result + ((getLmsProxyAuthUsername() == null) ? 0 : getLmsProxyAuthUsername().hashCode());
        result = prime * result + ((getLmsProxyAuthSecret() == null) ? 0 : getLmsProxyAuthSecret().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getActive() == null) ? 0 : getActive().hashCode());
        result = prime * result + ((getConnectionId() == null) ? 0 : getConnectionId().hashCode());
        result = prime * result + ((getIntegrationActive() == null) ? 0 : getIntegrationActive().hashCode());
        return result;
    }
}