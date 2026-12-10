package ch.ethz.seb.sebserver.webservice.datalayer.batis.model;

import jakarta.annotation.Generated;

public class ExamConfigurationMapRecord {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.institution_id")
    private Long institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.exam_id")
    private Long examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.configuration_node_id")
    private Long configurationNodeId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.encrypt_secret")
    private String encryptSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.client_group_id")
    private Long clientGroupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: exam_configuration_map")
    public ExamConfigurationMapRecord(Long id, Long institutionId, Long examId, Long configurationNodeId, String encryptSecret, Long clientGroupId) {
        this.id = id;
        this.institutionId = institutionId;
        this.examId = examId;
        this.configurationNodeId = configurationNodeId;
        this.encryptSecret = encryptSecret;
        this.clientGroupId = clientGroupId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: exam_configuration_map")
    public ExamConfigurationMapRecord() {
        super();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.institution_id")
    public Long getInstitutionId() {
        return institutionId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source field: exam_configuration_map.institution_id")
    public void setInstitutionId(Long institutionId) {
        this.institutionId = institutionId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.exam_id")
    public Long getExamId() {
        return examId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.exam_id")
    public void setExamId(Long examId) {
        this.examId = examId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.configuration_node_id")
    public Long getConfigurationNodeId() {
        return configurationNodeId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.configuration_node_id")
    public void setConfigurationNodeId(Long configurationNodeId) {
        this.configurationNodeId = configurationNodeId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.encrypt_secret")
    public String getEncryptSecret() {
        return encryptSecret;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.encrypt_secret")
    public void setEncryptSecret(String encryptSecret) {
        this.encryptSecret = encryptSecret == null ? null : encryptSecret.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.client_group_id")
    public Long getClientGroupId() {
        return clientGroupId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.client_group_id")
    public void setClientGroupId(Long clientGroupId) {
        this.clientGroupId = clientGroupId;
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", institutionId=").append(institutionId);
        sb.append(", examId=").append(examId);
        sb.append(", configurationNodeId=").append(configurationNodeId);
        sb.append(", encryptSecret=").append(encryptSecret);
        sb.append(", clientGroupId=").append(clientGroupId);
        sb.append("]");
        return sb.toString();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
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
        ExamConfigurationMapRecord other = (ExamConfigurationMapRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getInstitutionId() == null ? other.getInstitutionId() == null : this.getInstitutionId().equals(other.getInstitutionId()))
            && (this.getExamId() == null ? other.getExamId() == null : this.getExamId().equals(other.getExamId()))
            && (this.getConfigurationNodeId() == null ? other.getConfigurationNodeId() == null : this.getConfigurationNodeId().equals(other.getConfigurationNodeId()))
            && (this.getEncryptSecret() == null ? other.getEncryptSecret() == null : this.getEncryptSecret().equals(other.getEncryptSecret()))
            && (this.getClientGroupId() == null ? other.getClientGroupId() == null : this.getClientGroupId().equals(other.getClientGroupId()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getInstitutionId() == null) ? 0 : getInstitutionId().hashCode());
        result = prime * result + ((getExamId() == null) ? 0 : getExamId().hashCode());
        result = prime * result + ((getConfigurationNodeId() == null) ? 0 : getConfigurationNodeId().hashCode());
        result = prime * result + ((getEncryptSecret() == null) ? 0 : getEncryptSecret().hashCode());
        result = prime * result + ((getClientGroupId() == null) ? 0 : getClientGroupId().hashCode());
        return result;
    }
}