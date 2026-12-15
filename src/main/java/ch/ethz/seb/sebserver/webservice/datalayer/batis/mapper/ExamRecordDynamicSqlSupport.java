package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.joda.time.DateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ExamRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source Table: exam")
    public static final ExamRecord examRecord = new ExamRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.id")
    public static final SqlColumn<Long> id = examRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.institution_id")
    public static final SqlColumn<Long> institutionId = examRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.lms_setup_id")
    public static final SqlColumn<Long> lmsSetupId = examRecord.lmsSetupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.external_id")
    public static final SqlColumn<String> externalId = examRecord.externalId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.owner")
    public static final SqlColumn<String> owner = examRecord.owner;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.supporter")
    public static final SqlColumn<String> supporter = examRecord.supporter;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.type")
    public static final SqlColumn<String> type = examRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.quit_password")
    public static final SqlColumn<String> quitPassword = examRecord.quitPassword;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.browser_keys")
    public static final SqlColumn<String> browserKeys = examRecord.browserKeys;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.status")
    public static final SqlColumn<String> status = examRecord.status;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.lms_seb_restriction")
    public static final SqlColumn<Integer> lmsSebRestriction = examRecord.lmsSebRestriction;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.updating")
    public static final SqlColumn<Integer> updating = examRecord.updating;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.lastupdate")
    public static final SqlColumn<String> lastupdate = examRecord.lastupdate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.active")
    public static final SqlColumn<Integer> active = examRecord.active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.exam_template_id")
    public static final SqlColumn<Long> examTemplateId = examRecord.examTemplateId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.last_modified")
    public static final SqlColumn<Long> lastModified = examRecord.lastModified;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.quiz_name")
    public static final SqlColumn<String> quizName = examRecord.quizName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.quiz_start_time")
    public static final SqlColumn<DateTime> quizStartTime = examRecord.quizStartTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.quiz_end_time")
    public static final SqlColumn<DateTime> quizEndTime = examRecord.quizEndTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.lms_available")
    public static final SqlColumn<Integer> lmsAvailable = examRecord.lmsAvailable;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.followup_id")
    public static final SqlColumn<Long> followupId = examRecord.followupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source field: exam.exclude_from_deletion")
    public static final SqlColumn<Integer> excludeFromDeletion = examRecord.excludeFromDeletion;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source Table: exam")
    public static final class ExamRecord extends AliasableSqlTable<ExamRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<Long> lmsSetupId = column("lms_setup_id", JDBCType.BIGINT).withJavaProperty("lmsSetupId");

        public final SqlColumn<String> externalId = column("external_id", JDBCType.VARCHAR).withJavaProperty("externalId");

        public final SqlColumn<String> owner = column("owner", JDBCType.VARCHAR).withJavaProperty("owner");

        public final SqlColumn<String> supporter = column("supporter", JDBCType.VARCHAR).withJavaProperty("supporter");

        public final SqlColumn<String> type = column("type", JDBCType.VARCHAR).withJavaProperty("type");

        public final SqlColumn<String> quitPassword = column("quit_password", JDBCType.VARCHAR).withJavaProperty("quitPassword");

        public final SqlColumn<String> browserKeys = column("browser_keys", JDBCType.VARCHAR).withJavaProperty("browserKeys");

        public final SqlColumn<String> status = column("status", JDBCType.VARCHAR).withJavaProperty("status");

        public final SqlColumn<Integer> lmsSebRestriction = column("lms_seb_restriction", JDBCType.INTEGER).withJavaProperty("lmsSebRestriction");

        public final SqlColumn<Integer> updating = column("updating", JDBCType.INTEGER).withJavaProperty("updating");

        public final SqlColumn<String> lastupdate = column("lastupdate", JDBCType.VARCHAR).withJavaProperty("lastupdate");

        public final SqlColumn<Integer> active = column("active", JDBCType.INTEGER).withJavaProperty("active");

        public final SqlColumn<Long> examTemplateId = column("exam_template_id", JDBCType.BIGINT).withJavaProperty("examTemplateId");

        public final SqlColumn<Long> lastModified = column("last_modified", JDBCType.BIGINT).withJavaProperty("lastModified");

        public final SqlColumn<String> quizName = column("quiz_name", JDBCType.VARCHAR).withJavaProperty("quizName");

        public final SqlColumn<DateTime> quizStartTime = column("quiz_start_time", JDBCType.TIMESTAMP, "ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver").withJavaProperty("quizStartTime");

        public final SqlColumn<DateTime> quizEndTime = column("quiz_end_time", JDBCType.TIMESTAMP, "ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver").withJavaProperty("quizEndTime");

        public final SqlColumn<Integer> lmsAvailable = column("lms_available", JDBCType.INTEGER).withJavaProperty("lmsAvailable");

        public final SqlColumn<Long> followupId = column("followup_id", JDBCType.BIGINT).withJavaProperty("followupId");

        public final SqlColumn<Integer> excludeFromDeletion = column("exclude_from_deletion", JDBCType.INTEGER).withJavaProperty("excludeFromDeletion");

        public ExamRecord() {
            super("exam", ExamRecord::new);
        }
    }
}