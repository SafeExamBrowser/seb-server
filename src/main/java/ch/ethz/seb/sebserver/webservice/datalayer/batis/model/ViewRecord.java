package ch.ethz.seb.sebserver.webservice.datalayer.batis.model;

import jakarta.annotation.Generated;

public class ViewRecord {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.name")
    private String name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.columns")
    private Integer columns;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.position")
    private Integer position;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.template_id")
    private Long templateId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source Table: view")
    public ViewRecord(Long id, String name, Integer columns, Integer position, Long templateId) {
        this.id = id;
        this.name = name;
        this.columns = columns;
        this.position = position;
        this.templateId = templateId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source Table: view")
    public ViewRecord() {
        super();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.name")
    public String getName() {
        return name;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.name")
    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.columns")
    public Integer getColumns() {
        return columns;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.columns")
    public void setColumns(Integer columns) {
        this.columns = columns;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.position")
    public Integer getPosition() {
        return position;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.position")
    public void setPosition(Integer position) {
        this.position = position;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.template_id")
    public Long getTemplateId() {
        return templateId;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source field: view.template_id")
    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source Table: view")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", name=").append(name);
        sb.append(", columns=").append(columns);
        sb.append(", position=").append(position);
        sb.append(", templateId=").append(templateId);
        sb.append("]");
        return sb.toString();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source Table: view")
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
        ViewRecord other = (ViewRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getColumns() == null ? other.getColumns() == null : this.getColumns().equals(other.getColumns()))
            && (this.getPosition() == null ? other.getPosition() == null : this.getPosition().equals(other.getPosition()))
            && (this.getTemplateId() == null ? other.getTemplateId() == null : this.getTemplateId().equals(other.getTemplateId()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7890107+01:00", comments="Source Table: view")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getColumns() == null) ? 0 : getColumns().hashCode());
        result = prime * result + ((getPosition() == null) ? 0 : getPosition().hashCode());
        result = prime * result + ((getTemplateId() == null) ? 0 : getTemplateId().hashCode());
        return result;
    }
}