package ch.ethz.seb.sebserver.webservice.datalayer.batis.model;

import jakarta.annotation.Generated;

public class FeaturePrivilegeRecord {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: feature_privilege.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: feature_privilege.feature_id")
    private Long featureId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.user_uuid")
    private String userUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source Table: feature_privilege")
    public FeaturePrivilegeRecord(Long id, Long featureId, String userUuid) {
        this.id = id;
        this.featureId = featureId;
        this.userUuid = userUuid;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source Table: feature_privilege")
    public FeaturePrivilegeRecord() {
        super();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: feature_privilege.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: feature_privilege.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: feature_privilege.feature_id")
    public Long getFeatureId() {
        return featureId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.feature_id")
    public void setFeatureId(Long featureId) {
        this.featureId = featureId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.user_uuid")
    public String getUserUuid() {
        return userUuid;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.user_uuid")
    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid == null ? null : userUuid.trim();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", featureId=").append(featureId);
        sb.append(", userUuid=").append(userUuid);
        sb.append("]");
        return sb.toString();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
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
        FeaturePrivilegeRecord other = (FeaturePrivilegeRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getFeatureId() == null ? other.getFeatureId() == null : this.getFeatureId().equals(other.getFeatureId()))
            && (this.getUserUuid() == null ? other.getUserUuid() == null : this.getUserUuid().equals(other.getUserUuid()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getFeatureId() == null) ? 0 : getFeatureId().hashCode());
        result = prime * result + ((getUserUuid() == null) ? 0 : getUserUuid().hashCode());
        return result;
    }
}